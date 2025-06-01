package com.eva.akademikev.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Collections;
import java.util.Map;

@RequiredArgsConstructor
@Getter
public enum ExamPointEnum {
    KPSS(
            100.0,
            0.25,
            Map.ofEntries(
                    Map.entry("Genel Yetenek - Türkçe", 0.5),
                    Map.entry("Genel Yetenek - Matematik", 0.5),
                    Map.entry("Genel Kültür - Tarih", 0.3),
                    Map.entry("Genel Kültür - Coğrafya", 0.2),
                    Map.entry("Genel Kültür - Vatandaşlık", 0.5)
            ),
            "Kamu Personel Seçme Sınavı"
    ),
    YKS(
            500.0, // TYT ve AYT toplam puanını yansıtacak şekilde ayarlanabilir
            0.25,
            Map.ofEntries(
                    // TYT Dersleri
                    Map.entry("Türkçe", 3.3),              // TYT
                    Map.entry("Sosyal Bilimler", 3.4),     // TYT
                    Map.entry("Temel Matematik", 3.3),     // TYT
                    Map.entry("Fen Bilimleri", 3.4),       // TYT
                    // AYT Dersleri
                    Map.entry("Türk Dili ve Edebiyatı", 3.0),
                    Map.entry("Tarih-1", 2.8),
                    Map.entry("Coğrafya-1", 3.33),
                    Map.entry("Matematik", 3.0),           // AYT Matematik
                    Map.entry("Geometri", 3.0),            // AYT Geometri
                    Map.entry("Fizik", 2.85),
                    Map.entry("Kimya", 3.07),
                    Map.entry("Biyoloji", 3.07),
                    Map.entry("Tarih-2", 2.9),
                    Map.entry("Coğrafya-2", 2.9),
                    Map.entry("Felsefe Grubu", 3.0),
                    Map.entry("Din Kültürü ve Ahlak Bilgisi", 3.33)
            ),
            "Yükseköğretim Kurumları Sınavı (TYT ve AYT)"
    ),
    AGS(
            100.0,
            0.25,
            Map.ofEntries(
                    Map.entry("AGS Genel", 1.0)
            ),
            "Askeri Geçiş Sınavı"
    ),
    ALES(
            100.0,
            0.25,
            Map.ofEntries(
                    Map.entry("Sözel 1", 0.5),
                    Map.entry("Sözel 2", 0.5),
                    Map.entry("Sayısal 1", 0.5),
                    Map.entry("Sayısal 2", 0.5)
            ),
            "Akademik Personel ve Lisansüstü Eğitimi Giriş Sınavı"
    ),
    DGS(
            100.0,
            0.25,
            Map.ofEntries(
                    Map.entry("Sayısal", 0.5),
                    Map.entry("Sözel", 0.5)
            ),
            "Dikey Geçiş Sınavı"
    ),
    YDS(
            100.0,
            0.25,
            Map.ofEntries(
                    Map.entry("İngilizce", 2.0)
            ),
            "Yabancı Dil Sınavı"
    ),
    E_YDS(
            100.0,
            0.25,
            Map.ofEntries(
                    Map.entry("İngilizce", 2.0)
            ),
            "Elektronik Yabancı Dil Sınavı"
    ),
    MSÜ(
            100.0,
            0.25,
            Map.ofEntries(
                    Map.entry("Türkçe", 1.0),
                    Map.entry("Sosyal Bilgiler", 1.0),
                    Map.entry("Temel Matematik", 1.0),
                    Map.entry("Fen Bilimleri", 1.0)
            ),
            "Milli Savunma Üniversitesi Sınavı"
    ),
    LGS(
            100.0,
            0.25,
            Map.ofEntries(
                    Map.entry("Türkçe", 2.0),
                    Map.entry("T.C. İnkılap Tarihi ve Atatürkçülük", 1.0),
                    Map.entry("Din Kültürü ve Ahlak Bilgisi", 1.0),
                    Map.entry("İngilizce", 1.0),
                    Map.entry("Matematik", 2.0),
                    Map.entry("Fen Bilimleri", 2.0)
            ),
            "Liselere Geçiş Sistemi"
    );

    private final double totalScore;
    private final double incorrectPenalty;
    private final Map<String, Double> subjectWeights;
    private final String description;

    public double getTotalWeight() {
        return subjectWeights.values().stream().mapToDouble(Double::doubleValue).sum();
    }

    public void validate() {
        if (subjectWeights == null || subjectWeights.isEmpty()) {
            throw new IllegalStateException("Subject weights cannot be null or empty for exam: " + name());
        }
        if (totalScore <= 0) {
            throw new IllegalStateException("Total score must be positive for exam: " + name());
        }
        if (incorrectPenalty < 0) {
            throw new IllegalStateException("Incorrect penalty cannot be negative for exam: " + name());
        }
    }

    public Map<String, Double> getSubjectWeights() {
        return Collections.unmodifiableMap(subjectWeights);
    }

    static {
        for (ExamPointEnum exam : values()) {
            exam.validate();
        }
    }
}