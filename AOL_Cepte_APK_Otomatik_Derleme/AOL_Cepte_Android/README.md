# AÖL Cepte — Android Studio projesi

## İçerik
- Kotlin + Jetpack Compose arayüzü
- Mobil uyumlu ders seçimi ve sınav ekranları
- Seçilen dersin soru havuzundan rastgele 20 soru
- 20 soru / 100 puan, doğru-yanlış-boş hesabı
- Cevap anahtarı ve açıklama ekranı
- Her ders için 200 soru alt sınırı: 200'ün altındaysa sınav başlatma kapalı
- Soru havuzu `app/src/main/assets/questions.json` dosyasından okunur

## Android Studio'da açma
1. ZIP'i bir klasöre çıkarın.
2. Android Studio > **Open** ile `AOL_Cepte` klasörünü seçin.
3. Gradle senkronizasyonunun tamamlanmasını bekleyin.
4. Android SDK 35 ve JDK 17 kurulu olmalıdır.
5. Bir Android cihazı veya emülatör seçip **Run** tuşuna basın.

## Soru havuzu hakkında önemli not
Bu ilk sürümde 5 örnek ders için 200'er kayıtlık başlangıç/demo havuzu bulunur. Kayıtların `sourceType` alanı `ORIGINAL_DEMO` olarak işaretlidir; bunlar MEB'in çıkmış sınav soruları değildir. Aynı temel kazanım bilgisi farklı soru kalıplarıyla örneklendirilmiştir. Bu nedenle uygulama prototipini çalıştırmak ve 200 soru eşiğini test etmek için uygundur; yayıma hazır, uzman denetiminden geçmiş 200 farklı soru olarak değerlendirilmemelidir.

Gerçek sürümde:
- Önce MEB'in resmî AÖL çıkmış soru kitapçıkları ve cevap anahtarları doğrulanarak içe aktarılmalı.
- Her soruda ders, dönem, sınav yılı, kaynak URL/kitapçık, cevap anahtarı ve lisans/kullanım durumu saklanmalı.
- Eksik kalan soru sayısı konu/kazanım dağılımına göre özgün ve editör kontrolünden geçmiş sorularla tamamlanmalı.
- Uygulama, her ders için 200 doğrulanmış soru olmadan sınavı açmamalı.

## Soru JSON biçimi
Her kayıt şu alanları kullanır:
`id`, `subject`, `question`, `options` (4 seçenek), `answerIndex` (0-3), `explanation`, `sourceType`, `sourceNote`.

`sourceType` için önerilen değerler:
- `PAST_EXAM`: MEB çıkmış sınav sorusu (kaynak bilgisi zorunlu)
- `ORIGINAL_REVIEWED`: özgün ve editör kontrolünden geçmiş soru
- `ORIGINAL_DEMO`: yalnızca demo/test içeriği

## Resmî kaynaklar
- AÖL ana sayfa: https://aol.meb.gov.tr/
- AÖL sınava hazırlık / çıkmış sorular bağlantısı: AÖL sitesindeki "Sınava Hazırlık > Çıkmış Sınav Soruları"
- AÖL ders kitapları ve duyurular: https://aol.meb.gov.tr/

Not: MEB soru kitapçıklarının uygulama içinde çoğaltılması/yayımlanması öncesinde kullanım ve telif koşulları kontrol edilmelidir.
