# Görev zamanlama algoritmalarının karşılaştırılması

**Bulut Bilişim • Proje 31 • 231118027**

[PDF rapor](docs/rapor.pdf) · [Çalıştırılabilir paket](https://github.com/umitefe0/cloudsim-zamanlama-31/releases/latest) · [Deney kaydı](https://github.com/umitefe0/cloudsim-zamanlama-31/actions/runs/49379582231) · [Ölçümler](results/runs.csv) · [Atamalar](results/plans.csv)

Windows’ta sürüm ZIP dosyasını çıkarıp run.cmd dosyasını açın. Kaynaktan derleme adımları 3. bölümdedir.

## 1. Görev zamanlama algoritmalarının karşılaştırılması

### Özet

Farklı hızlarda dört sanal makine aynı anda gelen bir görev grubunu nasıl paylaşmalıdır? Bu çalışma, ilk gelen ilk hizmet alır (FCFS), döngüsel atama (Round Robin, RR) ve genetik algoritma (GA) yöntemlerini CloudSim Plus ile karşılaştırır. Her yönteme aynı 30 iş yükü verilmiş ve toplam 90 simülasyon yürütülmüştür.

Genetik algoritma üç yük düzeyinde de en düşük ortalama tamamlanma süresini verdi. FCFS’ye göre süre kazancı 30 görevde %14,37 iken 300 görevde %1,32’ye indi. RR görev sayılarını eşitledi, ancak yavaş makinelerde biriken iş son görevin bitişini geciktirdi.

![Şekil 1. İlk başlangıçtan son bitişe kadar geçen ortalama simülasyon süresi. Her sütun 10 koşuyu gösterir.](docs/g0.png)

### Araştırma sorusu

Görev sayısı arttıkça, görev uzunluklarını önceden bilen bir arama yöntemi basit bir kuyruk kuralına göre ne kadar zaman kazandırır? Karşılaştırmada son görevin bitişi, dört makinenin birlikte kiralanma maliyeti ve ortalama meşguliyet oranı izlenmiştir.

Anahtar kelimeler • Bulut bilişim, görev atama, heterojen kaynaklar, ayrık olay simülasyonu.

## 2. Sistem mimarisi ve iş yükü

![Şekil 2. Her dal aynı görev listesini alır. Her atama planı ayrı bir simülasyonda çalışır.](docs/mimari.png)

### Veri merkezi modeli

Tek sunucuda her biri 3.000 MIPS kapasiteli dört işlemci çekirdeği ve 16.384 MB RAM bulunur. Her sanal makine (VM) tek çekirdeklidir. CloudletSchedulerSpaceShared aynı VM üzerinde görevleri geliş sırasına göre, kesmeden ve tek tek yürütür. CPU talebi sabittir. Ağ ve disk darboğazları modellenmemiştir.

| VM | Hız (MIPS) | 60.000 MI için süre | Varsayımsal USD/saat |
| --- | --- | --- | --- |
| 0 | 1.000 | 60 s | 0,05 |
| 1 | 1.500 | 40 s | 0,08 |
| 2 | 2.000 | 30 s | 0,11 |
| 3 | 3.000 | 20 s | 0,19 |

### Tekrarlanabilir görev üretimi

Java Random için 231118027 ile 231118036 arasındaki 10 tam sayı tohum olarak kullanılır. Her görev, 1 ile 20 arasında eş olasılıklı bir tam sayının 6.000 ile çarpılmasıyla üretilir. Uzunluk milyon komut (MI), işlem hızı saniyede milyon komut (MIPS) cinsindendir.

Aynı tohumla üretilen 30 görev, 100 ve 300 görevlik listelerin ilk 30 elemanıdır. Böylece küçük küme korunarak yük büyütülür. Farklı büyüklükler birbirinden bağımsız örnekler olarak yorumlanmamalıdır.

## 3. Yöntem ve deneyin tekrarı

### FCFS  /  Ortak kuyruk

Tüm görevler başlangıçta hazırdır. Listedeki ilk görev, en erken boşalacak makineye atanır. Eşitlikte küçük VM numarası seçilir. Planner.fcfs, her atamadan sonra ilgili makinenin boşalma zamanına görev uzunluğu / makine hızı değerini ekler.

### Round Robin  /  Döngüsel atama

Sıfırdan başlayan i numaralı görev, i mod 4 numaralı VM’ye gider. Bu deneyde Round Robin sanal makine seçimi için kullanılır. Bir görevin işlemci süresi dilimlere ayrılmaz. Örneğin 300 görevde her makine tam 75 görev alır.

### Genetik algoritma  /  Bitiş süresini azaltma

Kromozomun her geni bir görevin VM numarasıdır. Uygunluk ölçütü dört makinedeki toplam işlem sürelerinin en büyüğüdür. 60 adayın ikisi FCFS ve RR planları, kalan 58’i rastgele atamalardır. Her nesilde en iyi iki aday korunur. Üçlü turnuva seçimi ve tek noktadan çaprazlama ile yeni adaylar üretilir.

Her gen 1/N olasılıkla rastgele yeniden atanır. Arama 100 nesil sürer ve rastgelelik tohumu iş yükü tohumuna 1.000 eklenerek elde edilir. Temel yöntemlerle başlatma GA’ya avantaj sağlar. Son plan simülatörde ölçülür. Arama süresi simülasyon saatine dahil edilmez.

### Kaynaktan çalıştırma

JDK 21 ve Maven 3.9.9 ile proje kökünde aşağıdaki komutları sırayla çalıştırın. İlk derleme için internet gerekir. Son komut bağımsız kontrol için Python 3 kullanır.

```sh
mvn clean package
java -jar target/proje31.jar
python verify.py
```

results/runs.csv her koşunun üç ölçümünü, results/plans.csv ise görev uzunluklarını ve üç atamayı saklar. Ayrı bir deneme klasörü için JAR komutunun sonuna target/replay eklenebilir. Doğrulama için python verify.py target/replay çalıştırılır.

### Bağımsız doğrulama

Windows ve Linux sonuçları satır sonları dışında eşleşti. verify.py atamaları okuyup her VM’nin ideal süresini toplar. Ölçülen süre ile en büyük toplam arasındaki en yüksek göreli fark %0,104’tür. Denetim eşiği %0,5 olarak belirlendi.

## 4. Ölçüm sonuçları

### Tablo 1. Her koşul için 10 tekrarın ortalaması

| Görev | Yöntem | Süre ± SS (s) | Maliyet (USD) | Kullanım (%) |
| --- | --- | --- | --- | --- |
| 30 | FCFS | 290,30 ± 35,85 | 0,03467 | 87,80 |
| 30 | RR | 553,36 ± 74,34 | 0,06610 | 54,47 |
| 30 | GA | 248,57 ± 17,79 | 0,02969 | 99,15 |
| 100 | FCFS | 876,23 ± 41,86 | 0,10466 | 97,14 |
| 100 | RR | 1661,34 ± 91,90 | 0,19844 | 60,06 |
| 100 | GA | 849,45 ± 45,42 | 0,10146 | 99,73 |
| 300 | FCFS | 2558,53 ± 78,69 | 0,30560 | 98,78 |
| 300 | RR | 4814,24 ± 279,08 | 0,57503 | 61,71 |
| 300 | GA | 2524,83 ± 69,00 | 0,30158 | 99,88 |

SS, koşular arasındaki örnek standart sapmadır. Süre, son görevin bitişi ile ilk görevin başlangıcı arasındaki farktır. VM hazırlığı bu aralığın dışındadır. Kullanım, görevlerin toplam yürütme süresinin dört kat tamamlanma süresine bölünmesiyle bulunur.

![Şekil 3. Dört VM’nin zamana göre ortalama meşguliyeti. Her VM eşit ağırlığa sahiptir.](docs/g2.png)

### Hız farkının etkisi

300 görevde RR için ortalama kullanım %61,71’dir. Hızlı VM’ler kendi kuyruklarını bitirdiğinde yavaş VM’lerin görevlerini devralamaz. FCFS’de boşalan VM sıradaki işi aldığı için kullanım %98,78’e çıkar. GA ise %99,88’e ulaşır.

## 5. Maliyet ve bulguların yorumu

![Şekil 4. Dört makinenin görev grubu boyunca birlikte kiralandığı varsayımıyla hesaplanan tutarlar.](docs/g1.png)

### Maliyet modeli

Saatlik örnek fiyatların toplamı 0,43 USD’dir. Tüm makineler ilk görevden son göreve kadar açık kabul edilir. T saniye cinsinden tamamlanma süresi olmak üzere tahmini maliyet C = T × 0,43 / 3.600 şeklinde hesaplanır. Bu fiyatlar deney için seçilmiştir.

300 görevde GA için 2.524,825 × 0,43 / 3.600 = 0,30158 USD elde edilir. Aynı koşulda RR ile fark 0,27345 USD, FCFS ile fark 0,00402 USD’dir. Sabit küme fiyatı nedeniyle maliyet ve süre aynı sıralamayı verir. Boşalan VM anında kapatılırsa bu ilişki değişebilir.

### Sonuç ve sınırlılıklar

FCFS’ye göre kazanç, ortalama süreler kullanılarak 100 × (FCFS − GA) / FCFS ile hesaplandı. 30, 100 ve 300 görevde sırasıyla yaklaşık %14,37, %3,06 ve %1,32 kazanç görüldü. Kuyruk uzadığında FCFS de hızlı makineleri meşgul tutabildiği için GA’nın ek katkısı azaldı.

Görev uzunlukları önceden biliniyorsa ve planlama için zaman varsa GA tercih edilebilir. Uzunluk tahmini zayıfsa ilk boşalan makineye iş veren FCFS pratik bir seçenektir. Sonuçlar çevrim içi gelişler, arızalar veya farklı fiyatlandırma modelleri için genellenemez. Sonraki deneyde planlama süresi ve tahmin hatası birlikte ölçülebilir.

## 6. Ek • Bulut çalıştırması ve doğrulama

![Şekil 5. GitHub Actions, 8344b30 sürümü. Linux üzerinde 90 koşu ve iki referans dosyası doğrulandı.](docs/actions.jpg)

![Şekil 6. GitHub Actions kullanım ekranında deney işinin süresi 24 saniyedir.](docs/usage.jpg)

### Harcama özeti ve denetim

Açık depodaki standart Ubuntu çalıştırıcısı için hesaplanan işlem bedeli 0 USD’dir. Kalıcı bulut kaynağı açılmadı. Dört VM simülasyon içindedir. Kullanım ekranındaki 24 saniye derleme ve testleri kapsar. Tablo 1’deki süreler sanal deney saatine aittir.

### Kaynaklar ve deney kayıtları

[1   CloudSim Plus 7.3.3  /  Java API belgeleri](https://javadoc.io/doc/org.cloudsimplus/cloudsim-plus/7.3.3/index.html)

[2   GitHub Docs  /  GitHub Actions billing](https://docs.github.com/en/billing/concepts/product-billing/github-actions)

[3   umitefe0/cloudsim-zamanlama-31  /  Deney 49379582231](https://github.com/umitefe0/cloudsim-zamanlama-31/actions/runs/49379582231)

### Yapay zekâ kullanım beyanı

OpenAI Codex, Java kodunu ve doğrulama betiğini yazmak, deneyleri yürütmek, GitHub Actions iş akışını kurmak, grafik ve mimari diyagram üretmek ve raporu hazırlamak için kullanıldı.
