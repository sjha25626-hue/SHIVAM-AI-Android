SHIVAM AI Android Voice Assistant - शुरुआती प्रोजेक्ट

महत्वपूर्ण:
- यह Android Studio source project है, तैयार APK नहीं।
- इस संस्करण में foreground voice recognition, Hindi TTS, YouTube खोलना, Accessibility swipe/back और user-authorized device lock का आधार है।
- यह अभी Groq/मौजूदा Termux SHIVAM AI चैट से जुड़ा नहीं है; arbitrary natural-language app control, wake-word ('Hey Shivam'), YouTube search/result tapping, और APK decompile/rebuild अभी लागू नहीं हैं।
- Android लगातार microphone उपयोग को सीमित करता है। Foreground notification दिखाई देगी; OEM battery saver सेवा रोक सकता है।
- Accessibility और Device Admin permissions संवेदनशील हैं; केवल अपनी डिवाइस पर स्पष्ट अनुमति देकर सक्षम करें।
- हमेशा सुनने वाली सुविधा के लिए यह SpeechRecognizer को दोबारा शुरू करता है, पर यह सच्चा offline low-power wake-word detector नहीं है और OS/Google speech service पर निर्भर है।

Build:
1. Android Studio में इस folder को Open करें।
2. Gradle sync पूरा करें।
3. USB debugging या emulator से Run करें।
4. Microphone permission दें।
5. Screen control के लिए Settings > Accessibility > SHIVAM AI सक्षम करें।
6. फोन लॉक कमांड के लिए ऐप का Device Admin permission अलग से सक्षम करें।

अगला विकास:
- Groq API के लिए सुरक्षित local Termux bridge endpoint जोड़ना।
- Wake-word engine (offline Vosk/Porcupine compatible) जोड़ना।
- Accessibility node-based tap/search controls और confirmation UI जोड़ना।
- Project workspace + Gradle build pipeline जोड़ना।
