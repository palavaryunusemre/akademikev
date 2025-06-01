package com.eva.akademikev.types.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class PaymentCallbackRequest {
    private String merchant_oid;    // Sizin oluşturduğunuz benzersiz sipariş numarası
    private String status;         // Ödeme durumu ("success" veya "failed")
    private String hash;           // PayTR tarafından gönderilen güvenlik hash'i
    private Long total_amount;   // Ödeme tutarı (örn: 99.50)
    private String fail_reason;    // Başarısız ödemelerde hata mesajı
    private String test_mode;      // Test modu durumu ("0" veya "1")
    // İsteğe bağlı alanlar
    private String payment_type;   // Ödeme tipi (kredi kartı, banka transferi vs.)
    private Integer installment;   // Taksit sayısı (varsa)
    private String currency;       // Para birimi (TL, USD, EUR vs.)
    private String payment_date;   // Ödeme tarihi
    private String merchant_id;
}
