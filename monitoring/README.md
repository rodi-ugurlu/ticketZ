## Prometheus Nedir?

**Prometheus** bir "metrik toplama" aracıdır. Düşün ki servislerinin sağlık durumunu sürekli kontrol eden bir doktor:

```
┌─────────────────┐     Her 15 saniyede bir     ┌─────────────────┐
│  Prometheus     │ ─────────────────────────▶  │ Spring Boot     │
│  (Metrik Toplayıcı)│      "CPU ne kadar?"      │ Servislerin     │
└─────────────────┘      "Kaç request geldi?"   └─────────────────┘
```

### Ne Tür Metrikler Toplar?
- **JVM Metrikleri**: Heap memory, garbage collection süresi
- **HTTP Metrikleri**: Request sayısı, response time, hata oranı
- **Sistem Metrikleri**: CPU, RAM kullanımı
- **Custom Metrikler**: Senin tanımladığın özel metrikler (örn: "kaç bilet satıldı")

---

## Grafana Nedir?

**Grafana** toplanan metrikleri **görselleştiren** araçtır. Prometheus'un topladığı verileri grafikler, tablolar ve panolara dönüştürür.

```
┌─────────────────┐     Veri Sor      ┌─────────────────┐
│  Grafana        │ ──────────────▶   │  Prometheus     │
│  (Dashboard)    │                   │  (Veri Kaynağı) │
└─────────────────┘                   └─────────────────┘
        │
        ▼
   📊 Güzel Grafikler!
```

---

## Nasıl Çalışır? (Pull Model)

1. **Spring Boot servisleri** `/actuator/prometheus` endpoint'inde metriklerini sunar
2. **Prometheus** her 15 saniyede bu endpoint'leri "çeker" (pull)
3. **Grafana** Prometheus'tan verileri alıp görselleştirir

```
Booking Service (/actuator/prometheus) ──┐
Order Service (/actuator/prometheus)   ──┼──▶ Prometheus ──▶ Grafana
Payment Service (/actuator/prometheus) ──┘
```

---

## Dosya Yapısı

```
ticketZ/
├── monitoring/
│   └── prometheus.yml    ← Prometheus ayarları
├── docker-compose.yaml   ← Prometheus + Grafana eklendi
└── booking-service/
    └── build.gradle.kts  ← micrometer-prometheus eklendi
```
