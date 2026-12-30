package com.example.data

class CockpitStrings(private val lang: AppLanguage) {
    private val th get() = lang == AppLanguage.TH

    val homeTab get() = if (th) "หน้าหลัก" else "Home"
    val appsTab get() = if (th) "แอป" else "Apps"
    val presetsTab get() = if (th) "ทางลัดรถ" else "Presets"
    val hudTab get() = if (th) "HUD ขับขี่" else "HUD"
    val settingsTab get() = if (th) "ตั้งค่า" else "Settings"

    val readyDrive get() = if (th) "พร้อมเดินทาง" else "READY"
    val gpsActive get() = if (th) "GPS ล็อก" else "GPS LOCK"
    val gpsSearching get() = if (th) "กำลังหา GPS" else "SEARCHING"
    val gpsOff get() = if (th) "GPS ปิด" else "GPS OFF"
    val gpsNoPerm get() = if (th) "เปิด GPS" else "Enable GPS"
    val gpsTapEnable get() = if (th) "แตะอนุญาต GPS" else "Allow GPS"
    val gpsTapSettings get() = if (th) "แตะเปิดตำแหน่ง" else "Turn on GPS"

    val speedUnit get() = "KM/H"
    val speedLimitLabel get() = if (th) "เตือนความเร็ว" else "Speed Limit"
    val speedExceeded get() = if (th) "เกินกำหนด" else "OVER LIMIT"

    // Live Map & HERE WeGo
    val mapCardTitle get() = if (th) "แผนที่ & พิกัดปัจจุบัน · HERE WeGo" else "LIVE MAP · HERE WeGo"
    val openHereWeGo get() = if (th) "นำทาง HERE WeGo" else "HERE WeGo"
    val findChargers get() = if (th) "หาจุดชาร์จ EV" else "EV Chargers"
    val mapWaitingGps get() = if (th) "แตะเพื่อเปิด GPS แสดงตำแหน่งจริงบนแผนที่" else "Tap to enable GPS for live map & address"
    val mapSearchingGps get() = if (th) "กำลังจับสัญญาณดาวเทียม GPS..." else "Acquiring GPS satellite fix..."
    val addressUnknown get() = if (th) "กำลังอ่านชื่อตำแหน่ง..." else "Resolving address..."
    val hereWeGoNotFound get() = if (th) "ไม่พบแอป HERE WeGo ในเครื่อง เปิดแผนที่สำรองแทน" else "HERE WeGo not installed; opening default map"

    // EV Battery & Range Calculator (Neta V II 36.1 kWh)
    val evBatteryTitle get() = if (th) "แบตเตอรี่ & ระยะทาง · 36.1 kWh" else "EV BATTERY · 36.1 kWh"
    val evBatteryNote get() = if (th) "ปรับ % แบตรถเพื่อคำนวณระยะทางจริง (ระบบ Android อ่าน CAN รถโดยตรงไม่ได้)" else "Set car SOC% to estimate real range (Android cannot read vehicle CAN directly)"
    val rangeRemaining get() = if (th) "วิ่งได้ประมาณ" else "EST. RANGE"
    val fullRangeLabel get() = if (th) "ระยะทางเต็ม 100% (จริง)" else "Full 100% Real Range"
    val lowBatteryWarn get() = if (th) "แบตต่ำ แนะนำค้นหาจุดชาร์จ" else "Low battery — find charger"

    // Nearby EV Chargers sheet
    val chargersSheetTitle get() = if (th) "จุดชาร์จ EV ใกล้ฉัน" else "Nearby EV Chargers"
    val chargersLoading get() = if (th) "กำลังค้นหาสถานีชาร์จใกล้พิกัดของคุณ..." else "Searching charging stations near you..."
    val chargersEmpty get() = if (th) "ไม่พบสถานีชาร์จในฐานข้อมูล OpenStreetMap ระยะ 15 กม." else "No OpenStreetMap chargers found within 15 km."
    val chargersNeedGps get() = if (th) "กรุณาเปิด GPS เพื่อค้นหาสถานีชาร์จใกล้คุณ" else "Enable GPS to search nearby stations."
    val searchInHereWeGo get() = if (th) "ค้นหาสถานีชาร์จใน HERE WeGo" else "Search Chargers in HERE WeGo"
    val navigateHere get() = if (th) "นำทาง" else "Go"
    val filterReachable get() = if (th) "ไปถึงได้" else "Reachable"
    val filterAll get() = if (th) "ทั้งหมด" else "All"
    val reachableOk get() = if (th) "ไปถึงได้" else "OK"
    val reachableTight get() = if (th) "ฉิวเฉียด" else "Tight"
    val reachableFar get() = if (th) "เกินระยะ" else "Out of range"

    // EV Charge Time & Cost Calculator
    val chargeCalcBtn get() = if (th) "เวลาชาร์จ" else "Charge Est."
    val chargeCalcTitle get() = if (th) "คำนวณเวลา & ค่าไฟชาร์จ" else "Charge Time & Cost"
    val targetSocLabel get() = if (th) "เป้าหมายแบต" else "Target SOC"
    val chargerPowerLabel get() = if (th) "กำลังไฟตู้ชาร์จ" else "Charger Power"
    val tariffLabel get() = if (th) "ค่าไฟต่อหน่วย (฿/kWh)" else "Rate (THB/kWh)"
    val energyNeededLabel get() = if (th) "พลังงานที่เติม" else "Energy"
    val estTimeLabel get() = if (th) "ใช้เวลาประมาณ" else "Est. Time"
    val estCostLabel get() = if (th) "ค่าไฟประมาณ" else "Est. Cost"
    val finishAtLabel get() = if (th) "เสร็จเวลา" else "Finish At"
    val alreadyReachedTarget get() = if (th) "แบตปัจจุบันถึงเป้าหมายแล้ว" else "Current SOC already meets target"

    // Favorite Places -> HERE WeGo
    val favPlacesTitle get() = if (th) "สถานที่ประจำ (แตะนำทางทันที)" else "Favorite Places"
    val saveCurrentGpsHere get() = if (th) "บันทึกพิกัด GPS ปัจจุบัน" else "Save Current GPS"
    val placeNotSaved get() = if (th) "ยังไม่ได้บันทึกพิกัด แตะเพื่อตั้งค่า" else "Not set — tap to save GPS"
    val placeNameLabel get() = if (th) "ชื่อสถานที่" else "Place Name"
    val savePlaceBtn get() = if (th) "บันทึกพิกัดนี้" else "Save Location"

    // Bluetooth OBD2 Reader
    val obdBtn get() = "OBD2"
    val obdTitle get() = if (th) "เชื่อมต่อ OBD2 Bluetooth (ELM327)" else "OBD2 Bluetooth (ELM327)"
    val obdDesc get() = if (th) "อ่านค่าแรงดันแบต 12V และข้อมูลจริงจากพอร์ต OBD2 ของรถ (ต้องมีอะแดปเตอร์ ELM327 จับคู่ไว้ก่อน)" else "Read real 12V voltage and speed PID from a paired ELM327 Bluetooth OBD2 adapter."
    val obdNeedPerm get() = if (th) "ต้องอนุญาตสิทธิ์ Bluetooth เพื่อแสดงรายการอุปกรณ์" else "Allow Bluetooth permission to list paired adapters."
    val obdAllowBt get() = if (th) "อนุญาต Bluetooth" else "Allow Bluetooth"
    val obdBtOff get() = if (th) "กรุณาเปิด Bluetooth บนเครื่อง" else "Turn on Bluetooth first."
    val obdNoDevices get() = if (th) "ไม่พบอุปกรณ์ที่จับคู่ไว้ กรุณาจับคู่ ELM327 ในตั้งค่า Bluetooth ก่อน" else "No paired devices found. Pair your ELM327 in Bluetooth settings first."
    val obdDisconnect get() = if (th) "ตัดการเชื่อมต่อ" else "Disconnect"
    val obdConnect get() = if (th) "เชื่อมต่อ" else "Connect"
    val obdConnected get() = if (th) "เชื่อมต่อแล้ว" else "Connected"
    val obdConnecting get() = if (th) "กำลังเชื่อมต่อ..." else "Connecting..."
    val obdVoltageLabel get() = if (th) "แรงดัน 12V" else "12V Aux"
    val obdSpeedLabel get() = if (th) "ความเร็ว PID" else "OBD Speed"

    // Auto Day/Night by Sun + Relax / Charge Mode
    val autoSunLabel get() = if (th) "สลับกลางวัน/กลางคืนอัตโนมัติ (ตามพระอาทิตย์)" else "Auto Day/Night (Sunrise/Sunset)"
    val relaxModeTitle get() = if (th) "โหมดพัก / รอชาร์จ" else "Relax & Charge Mode"
    val relaxExitBtn get() = if (th) "ออกจากโหมดพัก" else "Exit Relax Mode"
    val relaxDimLabel get() = if (th) "ความมืดหน้าจอ" else "Screen Brightness"
    val weatherRainHint get() = if (th) "ฝนตก · ระยะทางอาจลด ~5–8%" else "Rain · Range may drop ~5–8%"
    val weatherHotHint get() = if (th) "อากาศร้อน · แอร์กินไฟเพิ่มเล็กน้อย" else "Hot · AC may draw extra power"

    // Live Today's News Feed
    val newsCardTitle get() = if (th) "ข่าววันนี้" else "TODAY'S NEWS"
    val newsLoading get() = if (th) "กำลังโหลดข่าวล่าสุด..." else "Loading headlines..."
    val newsSeeAll get() = if (th) "ดูทั้งหมด" else "All"
    val newsTapHint get() = if (th) "แตะเพื่อเปิดอ่านในเบราว์เซอร์" else "Tap any headline to open in browser"
    val newsSheetTitle get() = if (th) "ข่าวอัปเดตวันนี้" else "Today's Headlines"
    val newsRetry get() = if (th) "ลองโหลดใหม่" else "Retry"
    val newsOpenError get() = if (th) "ไม่พบเบราว์เซอร์สำหรับเปิดลิงก์ข่าว" else "No browser found to open article"

    val tripTitle get() = if (th) "คอมพิวเตอร์ทริป" else "TRIP DATA"
    val tripDist get() = if (th) "ระยะทาง" else "DIST"
    val tripTime get() = if (th) "เวลา" else "TIME"
    val tripMax get() = if (th) "สูงสุด" else "MAX"
    val tripAvg get() = if (th) "เฉลี่ย" else "AVG"
    val reset get() = if (th) "รีเซ็ต" else "Reset"
    val altitude get() = if (th) "ความสูง" else "ALTITUDE"
    val coordinates get() = if (th) "พิกัด GPS" else "COORDS"
    val mirrorHud get() = if (th) "กลับด้าน HUD" else "Mirror HUD"
    val mirrorActive get() = if (th) "โหมดสะท้อนกระจก" else "HUD Mirrored"

    val mediaTitle get() = if (th) "ระบบมีเดีย" else "MEDIA DECK"
    val playing get() = if (th) "กำลังเล่นเสียง" else "NOW PLAYING"
    val standby get() = if (th) "พร้อมเล่น" else "STANDBY"
    val volume get() = if (th) "เสียง" else "VOL"
    val openMusic get() = if (th) "เพลง" else "Music"
    val openNav get() = if (th) "HERE Map" else "HERE Map"
    val voiceAssist get() = if (th) "สั่งเสียง" else "Voice"
    val sysSettings get() = if (th) "ตั้งค่ารถ" else "Car Set"

    // One-Tap Car Settings Preset Strings (Photo 1: ช่วยขับขี่ + Photo 2: ตั้งค่ารถ)
    val presetHeroTitle get() = if (th) "ทางลัดตั้งค่ารถ 1-TAP" else "1-TAP CAR SHORTCUT"
    val applyPresetNow get() = if (th) "กดทำงานทันที (1-TAP)" else "RUN NOW (1-TAP)"
    val viewChecklist get() = if (th) "ดูรายการ" else "Checklist"
    val appliedBadge get() = if (th) "กำลังใช้งาน" else "ACTIVE"
    val openPresetStudio get() = if (th) "จัดการทั้งหมด" else "Manage"
    val presetStudioTitle get() = if (th) "ทางลัดตั้งค่ารถ 1-TAP" else "One-Tap Car Shortcuts"
    val addNewPreset get() = if (th) "สร้างพรีเซ็ตใหม่" else "New Preset"
    val editPreset get() = if (th) "แก้ไขพรีเซ็ต" else "Edit Preset"
    val deletePreset get() = if (th) "ลบพรีเซ็ต" else "Delete"
    val presetNameLabel get() = if (th) "ชื่อทางลัด" else "Shortcut Name"
    val presetTagLabel get() = if (th) "แท็กสั้น" else "Short Tag"
    val pinOnHomeToggle get() = if (th) "แสดงทางลัดบนหน้าหลัก" else "Show shortcut on Home"

    // Tab labels matching Neta V II OEM screen
    val tabVehicleSettings get() = if (th) "ตั้งค่ารถ" else "Vehicle"
    val tabDrivingAssist get() = if (th) "ช่วยขับขี่" else "Driving Assist"
    val doorLockSection get() = if (th) "ล็อกประตู" else "Door Locks"
    val otherSection get() = if (th) "อื่นๆ" else "Others"

    // Tab 1: ตั้งค่ารถ (Photo 2)
    val autoLockTitle get() = if (th) "ล็อกเมื่อขับขี่" else "Auto Lock When Driving"
    val autoLockShort get() = if (th) "ล็อกอัตโนมัติ" else "Auto Lock"
    val lockSoundTitle get() = if (th) "เสียงเตือนล็อกรถ" else "Lock Alert Sound"
    val lockSoundShort get() = if (th) "เสียงล็อกรถ" else "Lock Sound"
    val pedestrianSoundTitle get() = if (th) "เสียงแจ้งเตือนคนเดินเท้า" else "Pedestrian Warning (AVAS)"
    val pedestrianSoundShort get() = if (th) "เสียงคนเดินเท้า" else "AVAS Sound"
    val carFinderModeTitle get() = if (th) "โหมดค้นหารถ" else "Car Finder Mode"
    val carFinderModeShort get() = if (th) "ค้นหารถ" else "Car Finder"
    val carFinderDurationTitle get() = if (th) "ระยะเวลาการค้นหารถ" else "Car Finder Duration"
    val wirelessChargingTitle get() = if (th) "ชาร์จโทรศัพท์แบบไร้สาย" else "Wireless Phone Charging"
    val wirelessChargingShort get() = if (th) "ชาร์จไร้สาย" else "Wireless Chg"

    // Tab 2: ช่วยขับขี่ (Photo 1)
    val adasSectionTitle get() = if (th) "ช่วยขับขี่ · Neta V II" else "Driving Assist (ADAS)"
    val fcwTitle get() = if (th) "ระบบช่วยเตือนเมื่อเสี่ยงต่อการชนรถคันหน้า" else "Forward Collision Warning"
    val fcwShort get() = if (th) "เตือนชนหน้า" else "FCW"
    val fcwSensitivityTitle get() = if (th) "ความไว" else "Sensitivity"
    val ldwTitle get() = if (th) "ระบบช่วยเตือนเมื่อรถออกนอกเลน" else "Lane Departure Warning"
    val ldwShort get() = if (th) "ออกนอกเลน" else "LDW"
    val fvsaTitle get() = if (th) "แจ้งเตือนรถคันหน้าเคลื่อนที่" else "Front Vehicle Start Alert"
    val fvsaShort get() = if (th) "คันหน้าเคลื่อน" else "FVSA"
    val hbaTitle get() = if (th) "ระบบเปิด-ปิดไฟสูงอัตโนมัติ" else "Auto High Beam Assist"
    val hbaShort get() = if (th) "ไฟสูงอัตโนมัติ" else "HBA"
    val aebTitle get() = if (th) "ระบบช่วยเบรกฉุกเฉินอัตโนมัติ" else "Auto Emergency Braking"
    val aebShort get() = if (th) "เบรกฉุกเฉิน" else "AEB"
    val statusOn get() = if (th) "เปิด" else "ON"
    val statusOff get() = if (th) "ปิด" else "OFF"

    // Accessibility 1-Tap Auto-Macro Status & Consent
    val macroReadyBadge get() = if (th) "ออโต้พร้อม" else "AUTO READY"
    val macroNeedPermBadge get() = if (th) "เปิดสิทธิ์ออโต้" else "ENABLE AUTO"
    val macroEnableTitle get() = if (th) "โหมดกดสวิตช์อัตโนมัติ (Accessibility)" else "Auto-Click Macro (Accessibility)"
    val macroReadyDesc get() = if (th) {
        "เปิดสิทธิ์แล้ว! เมื่อกดปุ่ม 1-TAP แอปจะปรับค่าเครื่องและเปิดหน้าตั้งค่ารถ Neta เพื่อช่วยสลับสวิตช์ทั้งหน้า ตั้งค่ารถ และ ช่วยขับขี่ ให้อัตโนมัติ"
    } else {
        "Enabled! Pressing 1-TAP applies launcher settings, opens Neta Car Settings, and automatically attempts to tap your switches across both tabs."
    }
    val macroNeedPermDesc get() = if (th) {
        "Android ไม่อนุญาตให้แอปสลับปุ่มรถโดยตรง หากต้องการกดครั้งเดียวแล้วให้แอปช่วยกดปุ่มหน้าตั้งค่ารถแทนคุณ กรุณาเปิดสิทธิ์ \"การเข้าถึง (Accessibility)\" ครั้งเดียว"
    } else {
        "Android restricts direct OEM vehicle control. Enable the optional Accessibility macro once so 1-TAP can auto-tap matching toggles inside Neta Car Settings."
    }
    val openAccessibilityBtn get() = if (th) "เปิดสิทธิ์การเข้าถึง" else "Enable Accessibility"
    val macroNoteHonest get() = if (th) {
        "หมายเหตุ: หากหน้าจอรถบางรุ่นวาดปุ่มแบบเฉพาะตัวและกดอัตโนมัติไม่ได้ แอปจะแสดงเช็กลิสต์ครบทั้ง 11 รายการให้ติ๊กตามได้ทันที"
    } else {
        "Note: If your head unit uses custom non-accessible views, the full 11-item checklist remains available for quick confirmation."
    }
    val autoApplyNote get() = macroNeedPermDesc
    val openCarSettingsBtn get() = if (th) "เปิดหน้าตั้งค่ารถ Neta" else "Open Car Settings"
    val instantAppliedTitle get() = if (th) "บันทึกค่าพร้อมทำงานแล้ว" else "Shortcut Ready"
    val checklistStepTitle get() = if (th) "รายการตั้งค่าทั้งหมด 11 ข้อ (ครบทั้ง 2 รูป)" else "All 11 Settings (Both Screenshots)"
    val carSettingsAppLabel get() = if (th) "แอปตั้งค่ารถ Neta (สำหรับเปิดด่วน)" else "Car Settings App Shortcut"

    val frequentAppsTitle get() = if (th) "แอปที่ใช้งานบ่อย" else "FREQUENT APPS"
    val managePins get() = if (th) "ทั้งหมด / แก้ไข" else "All / Edit"
    val emptyPinned get() = if (th) "ยังไม่มีแอปที่ปักหมุด แตะเพื่อเลือกแอปโปรด" else "No pinned apps yet. Tap to choose favorites."

    val searchAppsHint get() = if (th) "ค้นหาแอปบนจอรถ..." else "Search installed apps..."
    val noAppsMatch get() = if (th) "ไม่พบแอปที่ค้นหา" else "No matching apps found"
    val pinHome get() = if (th) "ปักหมุดหน้าหลัก" else "Pin to Home"
    val unpinHome get() = if (th) "เอาออกจากหน้าหลัก" else "Unpin from Home"
    val pinDock get() = if (th) "ปักหมุดแถบล่าง" else "Pin to Dock"
    val unpinDock get() = if (th) "เอาออกจากแถบล่าง" else "Unpin from Dock"
    val setNavApp get() = if (th) "ตั้งเป็นแอปนำทาง" else "Set as Navigation"
    val setMusicApp get() = if (th) "ตั้งเป็นแอปเพลง" else "Set as Music App"
    val openApp get() = if (th) "เปิดแอป" else "Open App"
    val appInfo get() = if (th) "ข้อมูลแอป" else "App Info"
    val navAssigned get() = "HERE"
    val musicAssigned get() = if (th) "เพลง" else "MUSIC"
    val dockAssigned get() = if (th) "แถบล่าง" else "DOCK"
    val homeAssigned get() = if (th) "หน้าหลัก" else "HOME"

    val weatherWaitGps get() = if (th) "รอ GPS" else "GPS WX"
    val weatherLoading get() = if (th) "โหลด..." else "SYNC..."
    val weatherRetry get() = if (th) "ลองใหม่" else "RETRY"

    val deviceBattery get() = if (th) "อุปกรณ์" else "DEV"
    val nightDim get() = if (th) "หรี่แสงจอ" else "Dimmer"
    val brightnessNormal get() = if (th) "ปกติ" else "Auto"

    val settingsTitle get() = if (th) "ตั้งค่า Launcher" else "Launcher Settings"
    val vehicleProfile get() = if (th) "ข้อมูลรถ & แบตเตอรี่" else "Vehicle & Battery"
    val vehicleNameLabel get() = if (th) "ชื่อรถที่แสดง" else "Vehicle Display Name"
    val vehicleSublabel get() = if (th) "ทะเบียน / ป้ายรอง" else "Plate / Sub-label"
    val appearance get() = if (th) "ธีมและบรรยากาศ" else "Appearance & Style"
    val themeMode get() = if (th) "โหมดหน้าจอ" else "Display Mode"
    val nightMode get() = if (th) "กลางคืน" else "Night"
    val dayMode get() = if (th) "กลางวัน" else "Day"
    val accentColor get() = if (th) "โทนสี" else "Color Tone"
    val backdropStyle get() = if (th) "พื้นหลังค็อกพิต" else "Cockpit Backdrop"
    val languageLabel get() = if (th) "ภาษา" else "Language"
    val clockFormat get() = if (th) "รูปแบบเวลา" else "Clock Format"
    val drivePrefs get() = if (th) "การขับขี่และความปลอดภัย" else "Driving & Safety"
    val dimLevelLabel get() = if (th) "ความสว่างในแอป (กลางคืน)" else "In-App Night Dimmer"
    val defaultLauncherSection get() = if (th) "ติดตั้งเป็นหน้าหลักของรถ" else "Default Car Home"
    val defaultLauncherBtn get() = if (th) "ตั้งเป็น Launcher หลัก" else "Set as Default Launcher"
    val defaultLauncherHint get() = if (th) {
        "หากติดตั้งบนจอ Neta V II แล้ว กดปุ่มนี้เพื่อเลือก Neta Launcher เป็นหน้าจอหลักแทน Launcher เดิม (กดปุ่มโฮมเมื่อไหร่จะกลับมาหน้านี้ทันที)"
    } else {
        "On your Neta V II Android head unit, tap above to select Neta Launcher as your default Home app."
    }
    val preferredAppsSection get() = if (th) "แอปทางลัดหลัก" else "Primary Shortcuts"
    val notSet get() = if (th) "ระบบตั้งค่าเริ่มต้น" else "System Settings"
    val save get() = if (th) "บันทึก" else "Save"
    val close get() = if (th) "ปิด" else "Close"
    val cancel get() = if (th) "ยกเลิก" else "Cancel"
    val manageShortcutsTip get() = if (th) {
        "กดค้างที่ไอคอนเพื่อปักหมุดหน้าหลัก / แถบล่าง / นำทาง / เพลง"
    } else {
        "Long-press any icon to pin to Home, Dock, Nav, or Music."
    }

    fun weatherLabel(code: Int): String = when (code) {
        0 -> if (th) "แจ่มใส" else "Clear"
        1, 2 -> if (th) "มีเมฆ" else "Cloudy"
        3 -> if (th) "เมฆมาก" else "Overcast"
        45, 48 -> if (th) "หมอก" else "Fog"
        51, 53, 55, 56, 57 -> if (th) "ฝนปรอย" else "Drizzle"
        61, 63, 65, 66, 67 -> if (th) "ฝนตก" else "Rain"
        80, 81, 82 -> if (th) "ฝนคะนอง" else "Showers"
        95, 96, 99 -> if (th) "พายุฝน" else "Storm"
        else -> if (th) "ปกติ" else "Fair"
    }
}
