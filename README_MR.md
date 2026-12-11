# SARA AI — Android Starter

हा Android 14 साठीचा सुरुवातीचा Kotlin + Jetpack Compose प्रोजेक्ट आहे.

## यात काय चालते
- SARA नावाची basic chat screen
- Android SpeechRecognizer द्वारे voice input (डिव्हाइस/भाषा सेवा उपलब्ध असल्यास)
- Android TextToSpeech द्वारे उत्तर वाचून दाखवणे
- साधे स्थानिक demo replies

## अजून काय जोडलेले नाही
- Online AI backend/API
- खरे offline LLM
- प्रत्यक्ष 3D animated avatar (सध्या stylized placeholder आहे)
- फोनमधील इतर apps नियंत्रित करणे
- alarms/reminders/calendar/email integrations

## फोनवरून पुढे कसे build कराल
1. AndroidIDE सारखे Android project build करू शकणारे IDE वापरा; ते उपलब्ध/सुसंगत आहे का हे Play Store किंवा अधिकृत स्रोतावर तपासा.
2. ZIP extract करून `SARA_Android_Starter` project उघडा.
3. Gradle sync आणि Android SDK 35 उपलब्ध असल्याची खात्री करा.
4. Build APK करा आणि Android च्या install prompts नुसार install करा.

जर तुमच्या IDE मध्ये Kotlin 2.0.20 / AGP 8.5.2 सुसंगत नसेल, तर IDE ने मागितलेल्या compatible versions नुसार Gradle plugin versions बदला.

## गोपनीयता व परवानगी
Microphone फक्त voice input साठी वापरला जातो. या starter मध्ये microphone permission मागितली जाते. कोणतीही वास्तविक संवेदनशील कृती किंवा बाह्य सेवा जोडलेली नाही.
