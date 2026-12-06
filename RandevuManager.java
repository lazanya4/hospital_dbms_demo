import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Date;
import java.sql.Time; // Saat işlemleri için gerekli kütüphane
import java.sql.SQLException;

public class RandevuManager {

    // CREATE İşlemi
    public static void randevuOlustur(int hastaId, int doktorId, Date randevuTarihi, Time randevuSaati, String randevuDurumu) {
        
        String query = "INSERT INTO randevu (Hasta_ID, Doktor_ID, Tarih, Saat, Durum) VALUES (?, ?, ?, ?, ?)";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query)) {

            prs.setInt(1, hastaId);
            prs.setInt(2, doktorId);
            prs.setDate(3, randevuTarihi);
            prs.setTime(4, randevuSaati); // SQL'in Time formatı
            prs.setString(5, randevuDurumu);

            prs.executeUpdate();
            System.out.println("Başarılı: " + hastaId + " numaralı hasta için, " + doktorId + " numaralı doktora '" + randevuDurumu + "' durumunda bir randevu oluşturuldu.");

        } catch (SQLException e) {
            if (e.getMessage().contains("foreign key constraint fails")) {
                System.out.println("Hata: Sistemde böyle bir Hasta veya Doktor bulunamadı, lütfen ID'leri kontrol edin.");
            } else {
                System.out.println("Randevu oluşturulurken bir hata meydana geldi: " + e.getMessage());
            }
        }
    }

    // READ İşlemi
    public static void randevulariListele() {
        String query = "SELECT r.Randevu_ID, " +
                       "h.Ad AS HastaAd, h.Soyad AS HastaSoyad, h.TC_Kimlik, " +
                       "d.Ad AS DoktorAd, d.Soyad AS DoktorSoyad, d.Uzmanlik, " +
                       "r.Tarih, r.Saat, r.Durum " +
                       "FROM randevu r " +
                       "INNER JOIN hasta h ON r.Hasta_ID = h.Hasta_ID " +
                       "INNER JOIN doktor d ON r.Doktor_ID = d.Doktor_ID";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query);
             ResultSet rs = prs.executeQuery()) {

            System.out.println("\n    HASTANE RANDEVU LİSTESİ    ");

            while (rs.next()) {
                int randevuId = rs.getInt("Randevu_ID");
                
                String hastaAdSoyad = rs.getString("HastaAd") + " " + rs.getString("HastaSoyad");
                String hastaTc = rs.getString("TC_Kimlik");
                
                String doktorAdSoyad = "Dr. " + rs.getString("DoktorAd") + " " + rs.getString("DoktorSoyad");
                String uzmanlik = rs.getString("Uzmanlik");
                
                Date tarih = rs.getDate("Tarih");
                Time saat = rs.getTime("Saat");
                String durum = rs.getString("Durum");

                System.out.println("Randevu ID: " + randevuId);
                System.out.println("Hasta     : " + hastaAdSoyad + " (TC: " + hastaTc + ")");
                System.out.println("Doktor    : " + doktorAdSoyad + " (" + uzmanlik + ")");
                System.out.println("Zaman     : " + tarih + " - " + saat + " | Durum: [" + durum.toUpperCase() + "]");
                System.out.println("--------------------------------------------------");
            }

        } catch (SQLException e) {
            System.out.println("Randevular listelenirken bir hata oluştu: " + e.getMessage());
        }
    }

    // UPDATE İşlemi (Randevu Durumu)
    public static void randevuDurumGuncelle(int randevuId, String yeniDurum) {
        String query = "UPDATE randevu SET Durum = ? WHERE Randevu_ID = ?";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query)) {

            prs.setString(1, yeniDurum);
            prs.setInt(2, randevuId);

            int etkilenenSatir = prs.executeUpdate();

            if (etkilenenSatir > 0) {
                System.out.println(randevuId + " numaralı randevunun durumu [" + yeniDurum.toUpperCase() + "] olarak güncellendi.");
            } else {
                System.out.println("Hata: Sistemde " + randevuId + " numaralı bir randevu bulunamadı.");
            }

        } catch (SQLException e) {
            System.out.println("Randevu durumu güncellenirken bir hata oluştu: " + e.getMessage());
        }
    }

    // UPDATE İşlemi (Randevu Tarih ve Saati)
    public static void randevuZamanGuncelle(int randevuId, Date yeniTarih, Time yeniSaat) {
        String query = "UPDATE randevu SET Tarih = ?, Saat = ? WHERE Randevu_ID = ?";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query)) {

            prs.setDate(1, yeniTarih);
            prs.setTime(2, yeniSaat);
            prs.setInt(3, randevuId);

            int etkilenenSatir = prs.executeUpdate();

            if (etkilenenSatir > 0) {
                System.out.println(randevuId + " numaralı randevunun vakti, " + yeniTarih + ", saat " + yeniSaat + " olarak değiştirildi.");
            } else {
                System.out.println("Hata: Sistemde " + randevuId + " numaralı bir randevu bulunamadı.");
            }

        } catch (SQLException e) {
            System.out.println("Randevu zamanı güncellenirken bir hata oluştu: " + e.getMessage());
        }
    }

    // DELETE İşlemi
    public static void randevuSil(int randevuId) {
        String query = "DELETE FROM randevu WHERE Randevu_ID = ?";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query)) {

                prs.setInt(1, randevuId);

                int etkilenenSatirSayisi = prs.executeUpdate();

                if (etkilenenSatirSayisi > 0) {
                    System.out.println(randevuId + " numaralı randevu sistemden silindi.");
                } else {
                    System.out.println("Hata: Sistemde " + randevuId + " numaralı bir randevu bulunamadı.");
                }

        } catch (SQLException e) {
            System.out.println("Randevu silinirken bir hata oluştu: " + e.getMessage());
        }
    }

    /*
    // Test amaçlı main metodu
    public static void main(String[] args) {
        randevuOlustur(1, 1, java.sql.Date.valueOf("2026-05-24"), java.sql.Time.valueOf("14:30:00"), "Aktif");
        randevulariListele();
    }
    */
}