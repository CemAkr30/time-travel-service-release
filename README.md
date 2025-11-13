## Zaman Makinesi Servisi

Bu proje, Spring Boot tabanlı uygulamalarda sistem saatini dinamik olarak yönetmek için profesyonel bir örnek sunar. REST API üzerinden verilen tarih/saat değeri uygulamanın tamamında geçerli hale gelir ve süreçler bu sanal zamana göre çalışır. Uygulama yeniden başlatılsa dahi sanal zaman korunur.

### Özellikler
- `Clock` bean’i merkezi olarak yönetilir ve uygulamadaki tüm `Clock` enjeksiyonları sanal zamanı görür.
- Sağlanan tarih/saat değeri dosya sistemi üzerinde saklanır; restart sonrası otomatik yüklenir.
- `Europe/Istanbul` varsayılan zaman dilimidir; talep edilirse yapılandırılabilir.
- REST API: zaman yolculuğu (`POST`), durumu görüntüleme (`GET`), yeniden gerçek zamana dönme (`DELETE`).
- Örnek domain servisi (`ReportService`) sanal zamana göre çalışmanın nasıl yaygınlaştırılacağını gösterir.
- Entegrasyon ve birim testleri, hem API davranışını hem de `TimeMachineService` kural setlerini doğrular.

### Mimari Genel Bakış
| Bileşen | Sorumluluk |
| --- | --- |
| `TimeMachineController` | REST uç noktalarını sunar. |
| `TimeMachineService` | Sanal saati yönetir, durum yükleme/kaydetme, reset işlemleri. |
| `TimeMachineClock` | `Clock` arayüzünü merkezi olarak sağlar. |
| `FileSystemTimeMachineStateRepository` | Sanal zamanın diske kalıcı yazılması/okunması. |
| `TimeMachineProperties` | Yapılandırma değerlerini (`state-file`, `default-zone`) tutar. |
| `ReportService` | Örnek domain servisi; sanal zamanın nasıl tüketileceğini gösterir. |

### Kurulum
```bash
./gradlew clean build
```

### Çalıştırma
```bash
./gradlew bootRun
```

Uygulama varsayılan olarak `http://localhost:8080` adresinde servis verir.

### Yapılandırma
`application.properties` içinde temel parametreler bulunur:
```properties
app.time-machine.default-zone=Europe/Istanbul
app.time-machine.state-file=var/time-machine/state.json
spring.jackson.deserialization.adjust-dates-to-context-time-zone=false
```

### REST API
| Endpoint | Metot | Açıklama |
| --- | --- | --- |
| `/api/v1/time-machine` | `GET` | Geçerli sanal zamanı döndürür. |
| `/api/v1/time-machine` | `POST` | Gönderilen `OffsetDateTime` değerine yolculuk yapar. |
| `/api/v1/time-machine` | `DELETE` | Sanal zamanı sıfırlar ve sistem saatine döner. |

`POST` isteği gövdesi:
```json
{
  "targetDateTime": "2030-05-12T09:30:00+03:00"
}
```

### Testler
Tüm testleri çalıştırmak için:
```bash
./gradlew test
```

Test öne çıkanları:
- `TimeMachineControllerIntegrationTest`: API uçlarını uçtan uca doğrular, disk kalıcılığını test eder.
- `TimeMachineServiceTest`: Hizmet katmanının zaman dilimi/offset yönetimini doğrular.

### HTTP Koleksiyonu
`http/time-machine-api.http` dosyası, REST çağrılarını hızlıca denemek için IDE (IntelliJ, VS Code REST Client vb.) ile kullanılabilir.

### Üretim İçin Öneriler
- `state-file` dizininin kalıcı depolama üzerinde olduğundan emin olun.
- Saat güncellemelerini audit log ile takip etmeyi değerlendirin.
*** End Patch

