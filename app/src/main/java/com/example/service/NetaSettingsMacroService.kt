package com.example.service

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.example.data.CarSettingPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class MacroStatus {
    IDLE,
    RUNNING,
    COMPLETED,
    TIMED_OUT,
}

data class MacroUiState(
    val status: MacroStatus = MacroStatus.IDLE,
    val presetName: String = "",
    val activeTabLabel: String = "",
    val matchedCount: Int = 0,
    val totalCount: Int = 11,
)

/**
 * Optional, user-enabled AccessibilityService that runs ONLY while a user-initiated
 * 1-Tap Car Shortcut macro is active. It reads exact Thai labels from the Neta V II
 * head unit's "ตั้งค่ารถ" and "ช่วยขับขี่" screens and clicks switches/segmented options
 * to match the user's preset.
 */
class NetaSettingsMacroService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var lastPassAtMs = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        _isServiceConnected.value = true
    }

    override fun onUnbind(intent: android.content.Intent?): Boolean {
        _isServiceConnected.value = false
        clearMacro()
        return super.onUnbind(intent)
    }

    override fun onInterrupt() {
        // No continuous feedback needed
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val preset = pendingPreset ?: return
        val pkg = event?.packageName?.toString() ?: return
        if (pkg == packageName) return

        val now = System.currentTimeMillis()
        if (now - macroStartedAtMs > MACRO_TIMEOUT_MS) {
            finishMacro(MacroStatus.TIMED_OUT, preset.name)
            return
        }
        if (now - lastPassAtMs < PASS_COOLDOWN_MS) return
        lastPassAtMs = now

        runCatching {
            val root = rootInActiveWindow ?: return
            processScreen(root, preset)
        }
    }

    private fun processScreen(root: AccessibilityNodeInfo, preset: CarSettingPreset) {
        val allNodes = mutableListOf<AccessibilityNodeInfo>()
        collectNodes(root, allNodes)

        // Check if we're currently inside the Vehicle Settings or Driving Assist tab
        val onVehicleTab = allNodes.any { nodeTextMatches(it, "ล็อกเมื่อขับขี่") || nodeTextMatches(it, "เสียงแจ้งเตือนคนเดินเท้า") || nodeTextMatches(it, "โหมดค้นหารถ") }
        val onAdasTab = allNodes.any { nodeTextMatches(it, "ระบบช่วยเตือนเมื่อเสี่ยงต่อการชนรถคันหน้า") || nodeTextMatches(it, "ระบบช่วยเบรกฉุกเฉินอัตโนมัติ") }

        var changedThisPass = false

        // 1. Handle Tab 1: ตั้งค่ารถ (Photo 2)
        if (onVehicleTab) {
            _uiState.value = _uiState.value.copy(activeTabLabel = "ตั้งค่ารถ")
            if (tryApplySwitch(allNodes, "auto_lock", "ล็อกเมื่อขับขี่", preset.autoLockOnDrive)) changedThisPass = true
            if (tryApplySwitch(allNodes, "lock_sound", "เสียงเตือนล็อกรถ", preset.lockSoundEnabled)) changedThisPass = true
            if (tryApplySegmented(allNodes, "ped_sound", "เสียงแจ้งเตือนคนเดินเท้า", preset.pedestrianSoundMode.labelTh)) changedThisPass = true
            if (tryApplySegmented(allNodes, "finder_mode", "โหมดค้นหารถ", preset.carFinderMode.labelTh)) changedThisPass = true
            if (tryApplySegmented(allNodes, "finder_dur", "ระยะเวลาการค้นหารถ", "${preset.carFinderDurationSec}s")) changedThisPass = true
            if (tryApplySwitch(allNodes, "wireless_chg", "ชาร์จโทรศัพท์แบบไร้สาย", preset.wirelessChargingEnabled)) changedThisPass = true

            val vehicleKeysDone = VEHICLE_KEYS.all { it in attemptedKeys }
            if (!vehicleKeysDone && !changedThisPass && !scrolledVehicleTab) {
                scrolledVehicleTab = tryScrollForward(allNodes)
                if (scrolledVehicleTab) return
            }

            if ((vehicleKeysDone || scrolledVehicleTab) && !changedThisPass) {
                if (!switchedToAdasTab && tryClickTab(allNodes, "ช่วยขับขี่")) {
                    switchedToAdasTab = true
                    _uiState.value = _uiState.value.copy(activeTabLabel = "ช่วยขับขี่")
                    return
                }
            }
        }

        // 2. Handle Tab 2: ช่วยขับขี่ (Photo 1)
        if (onAdasTab) {
            _uiState.value = _uiState.value.copy(activeTabLabel = "ช่วยขับขี่")
            if (tryApplySwitch(allNodes, "fcw", "ระบบช่วยเตือนเมื่อเสี่ยงต่อการชนรถคันหน้า", preset.fcwEnabled)) changedThisPass = true
            if (preset.fcwEnabled && tryApplySegmented(allNodes, "fcw_sens", "ความไว", preset.fcwSensitivity.labelTh)) changedThisPass = true
            if (tryApplySwitch(allNodes, "ldw", "ระบบช่วยเตือนเมื่อรถออกนอกเลน", preset.ldwEnabled)) changedThisPass = true
            if (tryApplySwitch(allNodes, "fvsa", "แจ้งเตือนรถคันหน้าเคลื่อนที่", preset.fvsaEnabled)) changedThisPass = true
            if (tryApplySwitch(allNodes, "hba", "ระบบเปิด-ปิดไฟสูงอัตโนมัติ", preset.hbaEnabled)) changedThisPass = true
            if (tryApplySwitch(allNodes, "aeb", "ระบบช่วยเบรกฉุกเฉินอัตโนมัติ", preset.aebEnabled)) changedThisPass = true

            val adasKeysDone = ADAS_KEYS.all { it in attemptedKeys }
            if (!adasKeysDone && !changedThisPass && !scrolledAdasTab) {
                scrolledAdasTab = tryScrollForward(allNodes)
                if (scrolledAdasTab) return
            }

            if ((adasKeysDone || scrolledAdasTab) && !changedThisPass) {
                if (!switchedToVehicleTab && VEHICLE_KEYS.any { it !in attemptedKeys }) {
                    if (tryClickTab(allNodes, "ตั้งค่ารถ")) {
                        switchedToVehicleTab = true
                        _uiState.value = _uiState.value.copy(activeTabLabel = "ตั้งค่ารถ")
                        return
                    }
                }
            }
        }

        // If neither tab's content is recognized yet, try tapping the ตั้งค่ารถ tab once
        if (!onVehicleTab && !onAdasTab && !switchedToVehicleTab) {
            if (tryClickTab(allNodes, "ตั้งค่ารถ")) {
                switchedToVehicleTab = true
                return
            }
        }

        updateMatchedCount(preset.name)

        val allDone = (VEHICLE_KEYS + ADAS_KEYS).all { it in attemptedKeys }
        if (allDone && !changedThisPass) {
            handler.postDelayed({
                if (pendingPreset?.id == preset.id) {
                    finishMacro(MacroStatus.COMPLETED, preset.name)
                }
            }, 600L)
        }
    }

    private fun tryClickTab(nodes: List<AccessibilityNodeInfo>, tabLabel: String): Boolean {
        val node = nodes.firstOrNull { nodeTextEquals(it, tabLabel) || nodeTextMatches(it, tabLabel) }
            ?: return false
        return clickSelfOrClickableParent(node)
    }

    private fun tryApplySwitch(
        nodes: List<AccessibilityNodeInfo>,
        key: String,
        label: String,
        desiredChecked: Boolean,
    ): Boolean {
        if (key in attemptedKeys) return false
        val labelNode = nodes.firstOrNull { nodeTextMatches(it, label) } ?: return false
        val row = findRowContainer(labelNode) ?: return false
        val switchNode = findCheckableInSubtree(row) ?: findClickableToggleInSubtree(row, labelNode)

        attemptedKeys.add(key)
        if (switchNode != null) {
            if (switchNode.isCheckable) {
                if (switchNode.isChecked != desiredChecked) {
                    return clickSelfOrClickableParent(switchNode)
                }
                return false
            } else {
                // Non-checkable custom OEM switch: mark seen without blindly toggling state
                return false
            }
        }
        return false
    }

    private fun tryApplySegmented(
        nodes: List<AccessibilityNodeInfo>,
        key: String,
        label: String,
        optionLabel: String,
    ): Boolean {
        if (key in attemptedKeys) return false
        val labelNode = nodes.firstOrNull { nodeTextMatches(it, label) } ?: return false
        val row = findRowContainer(labelNode) ?: return false

        val rowChildren = mutableListOf<AccessibilityNodeInfo>()
        collectNodes(row, rowChildren)

        val targetBtn = rowChildren.firstOrNull { n ->
            n != labelNode && nodeTextEquals(n, optionLabel)
        } ?: rowChildren.firstOrNull { n ->
            n != labelNode && nodeTextMatches(n, optionLabel)
        } ?: return false

        attemptedKeys.add(key)
        if (!targetBtn.isSelected) {
            return clickSelfOrClickableParent(targetBtn)
        }
        return false
    }

    private fun tryScrollForward(nodes: List<AccessibilityNodeInfo>): Boolean {
        val scrollable = nodes.firstOrNull { it.isScrollable } ?: return false
        return scrollable.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
    }

    private fun findRowContainer(labelNode: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        var current = labelNode.parent
        var depth = 0
        while (current != null && depth < 4) {
            if (current.childCount >= 2) return current
            current = current.parent
            depth++
        }
        return labelNode.parent
    }

    private fun findCheckableInSubtree(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)
        while (queue.isNotEmpty()) {
            val node = queue.removeFirst()
            if (node.isCheckable) return node
            for (i in 0 until node.childCount) {
                node.getChild(i)?.let { queue.add(it) }
            }
        }
        return null
    }

    private fun findClickableToggleInSubtree(
        root: AccessibilityNodeInfo,
        labelNode: AccessibilityNodeInfo,
    ): AccessibilityNodeInfo? {
        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)
        while (queue.isNotEmpty()) {
            val node = queue.removeFirst()
            val cls = node.className?.toString() ?: ""
            if (node != labelNode && (cls.contains("Switch", true) || cls.contains("Toggle", true) || cls.contains("CheckBox", true))) {
                return node
            }
            for (i in 0 until node.childCount) {
                node.getChild(i)?.let { queue.add(it) }
            }
        }
        return null
    }

    private fun clickSelfOrClickableParent(node: AccessibilityNodeInfo): Boolean {
        var cur: AccessibilityNodeInfo? = node
        var depth = 0
        while (cur != null && depth < 5) {
            if (cur.isClickable) {
                return cur.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
            cur = cur.parent
            depth++
        }
        return node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    private fun collectNodes(node: AccessibilityNodeInfo, out: MutableList<AccessibilityNodeInfo>) {
        if (out.size >= 400) return
        out.add(node)
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { collectNodes(it, out) }
        }
    }

    private fun nodeTextEquals(node: AccessibilityNodeInfo, target: String): Boolean {
        val t = node.text?.toString()?.trim()?.replace("\\s+".toRegex(), " ") ?: ""
        val d = node.contentDescription?.toString()?.trim()?.replace("\\s+".toRegex(), " ") ?: ""
        val norm = target.trim().replace("\\s+".toRegex(), " ")
        return t.equals(norm, ignoreCase = true) || d.equals(norm, ignoreCase = true)
    }

    private fun nodeTextMatches(node: AccessibilityNodeInfo, target: String): Boolean {
        val t = node.text?.toString()?.trim()?.replace("\\s+".toRegex(), " ") ?: ""
        val d = node.contentDescription?.toString()?.trim()?.replace("\\s+".toRegex(), " ") ?: ""
        val norm = target.trim().replace("\\s+".toRegex(), " ")
        return t.contains(norm, ignoreCase = true) || d.contains(norm, ignoreCase = true)
    }

    private fun updateMatchedCount(presetName: String) {
        _uiState.value = _uiState.value.copy(
            status = MacroStatus.RUNNING,
            presetName = presetName,
            matchedCount = attemptedKeys.size.coerceAtMost(TOTAL_ITEMS),
            totalCount = TOTAL_ITEMS,
        )
    }

    private fun finishMacro(status: MacroStatus, presetName: String) {
        val count = attemptedKeys.size.coerceAtMost(TOTAL_ITEMS)
        pendingPreset = null
        _uiState.value = MacroUiState(
            status = status,
            presetName = presetName,
            matchedCount = count,
            totalCount = TOTAL_ITEMS,
        )
    }

    companion object {
        private const val MACRO_TIMEOUT_MS = 28_000L
        private const val PASS_COOLDOWN_MS = 450L
        private const val TOTAL_ITEMS = 12 // 6 vehicle settings + 5 ADAS + FCW sensitivity

        private val VEHICLE_KEYS = listOf(
            "auto_lock", "lock_sound", "ped_sound", "finder_mode", "finder_dur", "wireless_chg"
        )
        private val ADAS_KEYS = listOf(
            "fcw", "ldw", "fvsa", "hba", "aeb"
        )

        @Volatile
        private var pendingPreset: CarSettingPreset? = null
        private var macroStartedAtMs = 0L
        private val attemptedKeys = mutableSetOf<String>()
        private var scrolledVehicleTab = false
        private var scrolledAdasTab = false
        private var switchedToAdasTab = false
        private var switchedToVehicleTab = false

        private val _isServiceConnected = MutableStateFlow(false)
        val isServiceConnected: StateFlow<Boolean> = _isServiceConnected.asStateFlow()

        private val _uiState = MutableStateFlow(MacroUiState())
        val uiState: StateFlow<MacroUiState> = _uiState.asStateFlow()

        fun startMacro(preset: CarSettingPreset) {
            attemptedKeys.clear()
            scrolledVehicleTab = false
            scrolledAdasTab = false
            switchedToAdasTab = false
            switchedToVehicleTab = false
            macroStartedAtMs = System.currentTimeMillis()
            pendingPreset = preset
            _uiState.value = MacroUiState(
                status = MacroStatus.RUNNING,
                presetName = preset.name,
                activeTabLabel = "ตั้งค่ารถ",
                matchedCount = 0,
                totalCount = TOTAL_ITEMS,
            )
        }

        fun clearMacro() {
            pendingPreset = null
            attemptedKeys.clear()
            _uiState.value = MacroUiState(status = MacroStatus.IDLE)
        }

        fun isAccessibilityEnabled(context: Context): Boolean {
            if (_isServiceConnected.value) return true
            return runCatching {
                val expected = ComponentName(context, NetaSettingsMacroService::class.java).flattenToString()
                val enabled = Settings.Secure.getString(
                    context.contentResolver,
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
                ) ?: return false
                enabled.split(':').any { it.equals(expected, ignoreCase = true) }
            }.getOrDefault(false)
        }
    }
}
