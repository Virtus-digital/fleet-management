# Virtus fork'u

Bu depo [openremote/fleet-management](https://github.com/openremote/fleet-management)'ın
Virtus Digital fork'u. Amaç: Teltonika FMC150 araç takip cihazlarını Virtus'un
OpenRemote kurulumuna (fra kümesi, `deploy` deposu → `platform-fra/openremote`)
bağlamak.

## Upstream'den farklar

| Dosya | Değişiklik | Neden |
|---|---|---|
| `gradle.properties` | `openremoteVersion` 1.30.0 → **1.34.1** | Kümedeki manager 1.34.1; uzantı aynı sürüme karşı derlenmeli. |
| `manager/.../TeltonikaConfigurationFactory.java` | İlk açılışta oluşturulan model yapılandırması **FMC150** (upstream FMC003) | Cihazlarımız FMC150. Parametre listesi aynı (`deployment/manager/fleet/FMC003.json`, Teltonika'nın FMB/FMC ortak AVL ID listesi). |
| `manager/.../TeltonikaMQTTHandler.java` | Cihaz yalnız **kendi IMEI'sinin** konularını kullanabiliyor: `data`'ya yazar, `commands`'ı dinler. `commands`'a yalnız sunucu yazar. | Konudaki IMEI bağlantının MQTT istemci kimliğiyle (cihazın IMEI'si) karşılaştırılıyor. Kimliği doğrulamak öndeki TLS katmanının işi. |
| `manager/.../TeltonikaConfiguration.java`, `TeltonikaMQTTHandler.java` | Yalnız **listedeki IMEI'ler** konularını kullanabiliyor. Liste, `master` realm'ındaki "Teltonika Device Configuration" varlığının `deviceIMEIWhitelist` alanı. | Cihaz ekleme ve çıkarma OpenRemote ekranından yapılsın. Upstream'de alan var ama hiç kontrol edilmiyor. **Alan yoksa ya da boşsa hiçbir cihaz geçemez.** Değişiklik en geç 1 dakikada geçerli olur. |
| `test/.../TeltonikaTopicAccessTest.groovy`, `.github/workflows/virtus-test.yml` | Bu iki sınırın testi, her PR'da | Servis gerektirmiyor. `TeltonikaMQTTProtocolTest` PostgreSQL ve Keycloak istiyor, burada koşmuyor. |
| `virtus/Dockerfile`, `.github/workflows/virtus-uzanti.yml` | Uzantı imajı | Manager imajı değişmiyor; bu imaj yalnız jar'ları ve parametre listesini taşıyor. |

Upstream'in `.github/workflows/ci_cd.yml`'i bu dalda **silindi**: OpenRemote'un kendi
dağıtım ortamına gönderiyor. `gh workflow disable` ile kapatılamadı — iş fork'ta hiç
kayıtlı değildi (main'e push olmadı), kayıt ancak main'e push ya da PR'la olurdu ve o
an koşardı. Silmek, bu daldan açılacak bir PR'da da koşmamasını sağlıyor.

## İmaj

`ghcr.io/virtus-digital/fleet-management-uzanti:or<openremote-sürümü>-<commit>`

İçerik:

- `/filo/extensions/` — `fleet-management-{model,agent,manager}-*.jar`
- `/filo/fleet/FMC003.json` — Teltonika parametre listesi (işleyici bu yolu sabit okuyor)

Manager Deployment'ı bir başlangıç konteyneriyle bunları
`/deployment/manager/extensions` ve `/deployment/manager/fleet`'e kopyalıyor.

Paket **private**; kümede paylaşılan `ghcr-pull` kimliğiyle çekiliyor (paket bu
repoya bağlı, erişim repodan devralınıyor).

### Kullanılan imaj

| Etiket | Digest | Commit | Koşu |
|---|---|---|---|
| `or1.34.1-fbf7d5b195d1` | `sha256:858ae3b1373960bebaf1c12c8fd05b67ba09cf3bf05568b28a2ad487fd65b186` | `fbf7d5b195d112d37a648614016acf113ac7cc3a` | `49504169830` |

İçindeki dosyalar (workflow özetinden; imajdan okunan değerlerle birebir,
2026-12-15'te ölçüldü):

```
c4860a15791c1958886d8f72cf1e00585d0a25893d59103e83bd7a130b701e3c  extensions/fleet-management-agent-1.0-SNAPSHOT.jar
a8a643cacebf644fa5ee05c81a5730e7c31cb2b34f8eb5a533b4481076c344bc  extensions/fleet-management-manager-1.0-SNAPSHOT.jar
4e1e2921e108681711c136ea2f90f89164abb25bcd32820c269a600855da8201  extensions/fleet-management-model-1.0-SNAPSHOT.jar
9dab38aa38f0696a2dbfa085997ca3290ec231b27a1d70b42c98f21760623069  fleet/FMC003.json
```

Kaynağı doğrulamak (build provenance):

```bash
gh attestation verify oci://ghcr.io/virtus-digital/fleet-management-uzanti@sha256:858ae3b1373960bebaf1c12c8fd05b67ba09cf3bf05568b28a2ad487fd65b186 \
  -R Virtus-digital/fleet-management
```

Kullanıldığı yer: `Virtus-digital/deploy` → `platform-fra/openremote/manifests/deployment-manager.yaml`
(`filo-uzanti`), yordam aynı dizinde `ETKINLESTIRME.md` adım 10.

Bu dosyada yalnız `.md` değişince imaj yeniden derlenmiyor (workflow `paths-ignore`).

## OpenRemote sürümü yükseltilirken

`gradle.properties`'teki `openremoteVersion` manager imajıyla **aynı** olmalı. İkisi
aynı PR'da değişir; uzantı yeni sürüme karşı derlenmeden manager yükseltilmez.

## Lisans

Upstream AGPL-3.0; bu fork ve değişiklikleri de AGPL-3.0 altında ve herkese açık.
