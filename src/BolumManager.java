import java.sql.Connection;
import java.sql.PreparedStatement; //SQL sorgularını veritabanına gönderen kuryedir. Normal Statement yerine bu kullanılır çünkü içine dışarıdan zararlı kod sızmasını (SQL Injection saldırılarını) engeller. Verileri özel bir güvenlik kalkanıyla paketler.
import java.sql.ResultSet;         //Veritabanındaki veri "okunduğunda" (SELECT), gelen tablonun Java'nın içinde satır satır gezilebilmesini sağlayan bir okuyucu/imleç nesnesidir.
import java.sql.SQLException;

public class BolumManager {
    
    // CREATE İşlemi
    public static void bolumEkle(String bolumAdi, String dahiliNo) { // Bolum_ID input olarak yok, çünkü kendisi zaten AUTO_INCREMENT (otomatik arttırma) hâlinde.
        String query = "INSERT INTO bolum (Bolum_Adi, Dahili_Telefon) VALUES (?, ?)"; // ? -> Placeholder (Yer Tutucu / Parametre Tutucu)

        try (Connection baglanti = DatabaseConnection.getConnection(); // try-with-resources yapısı: İşlem bitince bağlantıyı otomatik kapatır.
             PreparedStatement prs = baglanti.prepareStatement(query)) {
                
                prs.setString(1, bolumAdi); // Soru işaretlerinin / Parametre Tutucuların (?) yerine dışarıdan gelen verileri güvenli bir şekilde yerleştiriyoruz.
                prs.setString(2, dahiliNo);

                prs.executeUpdate(); // Sorguyu veritabanında çalıştır
                System.out.println(bolumAdi + " bölümü sisteme başarıyla eklendi.");

        } catch (SQLException e) {
            System.out.println("Bölüm eklenirken bir hata oldu: " + e.getMessage());
        }
    }

    // READ İşlemi
    public static void bolumleriListele() {
        String query = "SELECT * FROM bolum";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query);
             ResultSet rs = prs.executeQuery()) {
                
            System.out.println("\n    HASTANE BÖLÜMLERİ    ");
            while (rs.next()) { // next() metodu, bir kaynaktan (rs) bir sonraki kullanılabilir veri parçasını alır. Boolean döndürür.
                int id = rs.getInt("Bolum_ID");
                String ad = rs.getString("Bolum_Adi");
                String tel = rs.getString("Dahili_Telefon");

                System.out.println("ID: " + id + " | Bölüm Ad: " + ad + " | Dahili Telefon: " + tel);
            }
            System.out.println("-------------------------\n");

        } catch (SQLException e) {
            System.out.println("Bölümler listelenirken bir hata oluştu: " + e.getMessage());
        }
    }

    // UPDATE İşlemi (İsim)
    public static void bolumAdiGuncelle(int bolumId, String yeniAd) {
        String query = "UPDATE bolum SET Bolum_Adi = ? WHERE Bolum_ID = ?";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query)) {

                prs.setString(1, yeniAd);
                prs.setInt(2, bolumId);

                int etkilenenSatirSayisi = prs.executeUpdate();

                if (etkilenenSatirSayisi > 0) {
                    System.out.println(bolumId + " numaralı bölümün adı başarıyla güncellendi.");
                } else {
                    System.out.println("Hata: Güncellenecek " + bolumId + " numaralı bölüm bulunamadı.");
                }

        } catch (SQLException e) {
            System.out.println("Düzenleme sırasında bir hata oluştu: " + e.getMessage());
        }
    }

    // UPDATE İşlemi (Dahili Telefon)
    public static void bolumTelGuncelle(int bolumId, String yeniTel) {
        String query = "UPDATE bolum SET Dahili_Telefon = ? WHERE Bolum_ID = ?";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query)) {

                prs.setString(1, yeniTel);
                prs.setInt(2, bolumId);

                int etkilenenSatirSayisi = prs.executeUpdate();

                if (etkilenenSatirSayisi > 0) {
                    System.out.println(bolumId + " numaralı bölümün dahili telefonu başarıyla güncellendi.");
                } else {
                    System.out.println("Hata: Güncellenecek " + bolumId + " numaralı bölüm bulunamadı.");
                }

        } catch (SQLException e) {
            System.out.println("Düzenleme sırasında bir hata oluştu: " + e.getMessage());
        }
    }

    // DELETE İşlemi
    public static void bolumSil(int bolumId) {
        String query = "DELETE FROM bolum WHERE Bolum_ID = ?";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query)) {

            prs.setInt(1, bolumId);
            int etkilenenSatirSayisi = prs.executeUpdate();

            if (etkilenenSatirSayisi > 0) {
                System.out.println(bolumId + " numaralı bölüm, sistemden başarıyla silindi.");
            } else {
                System.out.println("Hata: Veritabanında " + bolumId + " numaralı bir bölüm bulunamadı.");
            }

        } catch (SQLException e) {
            System.out.println("Silme sırasında bir hata oluştu: " + e.getMessage());
        }
    }

    /*
    // Test amaçlı main metodu
    public static void main(String[] args) {
        bolumEkle("Kardiyoloji", "101");
        bolumEkle("Dahiliye", "102");
        bolumEkle("Nöroloji", "103");
        bolumEkle("Çocuk Sağlığı ve Hastalıkları", "104");

        bolumleriListele();

        bolumGuncelle(4, "Çocuk Hastalıkları", "201");
        
    }
    */

}