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

## OpenRemote sürümü yükseltilirken

`gradle.properties`'teki `openremoteVersion` manager imajıyla **aynı** olmalı. İkisi
aynı PR'da değişir; uzantı yeni sürüme karşı derlenmeden manager yükseltilmez.

## Lisans

Upstream AGPL-3.0; bu fork ve değişiklikleri de AGPL-3.0 altında ve herkese açık.
