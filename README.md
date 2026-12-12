# Rudra Launcher (starter project)

यह Android Studio के लिए एक शुरुआती Kotlin प्रोजेक्ट है।

## अभी शामिल
- साधारण होम स्क्रीन
- बटन से हिंदी voice recognition
- Google पर बोले गए शब्दों की खोज
- YouTube और WhatsApp खोलना
- टॉर्च चालू/बंद
- Android Text-to-Speech से हिंदी जवाब

## APK कैसे बनाएँ
1. ZIP extract करें।
2. Android Studio में `RudraLauncher` फ़ोल्डर खोलें।
3. Gradle sync पूरा होने दें।
4. फोन/एम्युलेटर चुनें और Run करें।
5. APK के लिए Build > Build Bundle(s) / APK(s) > Build APK(s) चुनें।

## जरूरी सीमाएँ
यह शुरुआती संस्करण है, पूरा Jarvis-जैसा सिस्टम नहीं।
- यह लगातार बैकग्राउंड में नहीं सुनता और लॉक स्क्रीन पर wake-word नहीं चलाता।
- Voice Match अभी लागू नहीं है। Android के सामान्य speech recognition से किसी व्यक्ति की पहचान सुरक्षित रूप से प्रमाणित नहीं होती।
- WhatsApp संदेश भेजना अभी लागू नहीं है; यह केवल WhatsApp खोलता है।
- AI से बातचीत के लिए सुरक्षित backend/API integration और इंटरनेट सेवा जोड़नी होगी। API keys ऐप में सीधे न रखें।
- Android की अनुमति और निर्माता की बैटरी/बैकग्राउंड सीमाएँ लागू होंगी।

माइक्रोफोन केवल उपयोगकर्ता द्वारा Voice Command दबाने पर इस्तेमाल होता है।
