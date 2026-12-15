# Virtus: OpenRemote manager'a eklenen filo uzantisi (Teltonika MQTT isleyicisi
# + arac varlik modeli). Manager imaji DEGISMIYOR: bu imaj yalniz uzanti jar'larini
# ve Teltonika parametre listesini tasiyor; deploy deposundaki manager Deployment'i
# bir baslangic konteyneriyle /deployment/manager/{extensions,fleet}'e kopyaliyor.
# Icerik `.github/workflows/virtus-uzanti.yml`'de toplanir (ayrinti VIRTUS.md).
FROM docker.io/library/alpine:3.22@sha256:49340b346798875b5592e5d420241f2f9cfba5f47e62ebb1446a1b34734e898f
COPY extensions/ /filo/extensions/
COPY fleet/ /filo/fleet/
USER 65534:65534
