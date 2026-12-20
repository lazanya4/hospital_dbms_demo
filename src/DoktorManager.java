import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DoktorManager {

    // CREATE İşlemi
    public static void doktorEkle(String ad, String soyad, String uzmanlik, String tcKimlik, int bolumId) {
        String query = "INSERT INTO doktor (Ad, Soyad, Uzmanlik, TC_Kimlik, Bolum_ID) VALUES (?, ?, ?, ?, ?)";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query)) {

                prs.setString(1, ad);
                prs.setString(2, soyad);
                prs.setString(3, uzmanlik);
                prs.setString(4, tcKimlik);
                prs.setInt(5, bolumId);

                prs.executeUpdate();
                System.out.println("Dr. " + ad + " " + soyad + ", " + bolumId + " numaralı bölüme başarıyla eklendi.");

        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry")) {
                System.out.println("Hata: Bu T.C. Kimlik numarası ile sistemde zaten bir doktor kayıtlı.");
            } else {
                System.out.println("Doktor eklenirken bir hata oluştu: " + e.getMessage());
            }
        }
    }

    // READ İşlemi
    public static void doktorlariListele() {
        String query = "SELECT * FROM doktor";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query);
             ResultSet rs = prs.executeQuery()) {

                System.out.println("\n    HASTANE DOKTORLARI    ");
                while (rs.next()) {
                    int id = rs.getInt("Doktor_ID");
                    String ad = rs.getString("Ad");
                    String soyad = rs.getString("Soyad");
                    String uzmanlik = rs.getString("Uzmanlik");
                    String tc = rs.getString("TC_Kimlik");
                    int bolumId = rs.getInt("Bolum_ID");
                
                    System.out.println("ID: " + id + " | Dr. " + ad + " " + soyad + " | Uzmanlık: " + uzmanlik +  " | TC: " + tc + " | Bölüm ID: " + bolumId);
                }
                System.out.println("--------------------------\n");

        } catch (SQLException e) {
                System.out.println("Doktorlar listelenirken bir hata oluştu: " + e.getMessage());
        }
    }

    // READ İşlemi (Filtreli)
    public static void doktorlariListele(int BolumId) {
        String query = "SELECT * FROM doktor WHERE Bolum_ID = ?";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query)) {

            prs.setInt(1, BolumId);

            try (ResultSet rs = prs.executeQuery()) {
                
                System.out.println("\n    " + BolumId + " NUMARALI BÖLÜMÜN DOKTORLARI    ");
                
                boolean doktorBulundu = false;

                while (rs.next()) {
                    doktorBulundu = true;
                    int id = rs.getInt("Doktor_ID");
                    String ad = rs.getString("Ad");
                    String soyad = rs.getString("Soyad");
                    String uzmanlik = rs.getString("Uzmanlik");
                    String tc = rs.getString("TC_Kimlik");
                    
                    System.out.println("ID: " + id + " | Dr. " + ad + " " + soyad + " | Uzmanlık: " + uzmanlik + " | TC: " + tc);
                }

                if (!doktorBulundu) {
                    System.out.println("Bilgi: Bu bölüme henüz atanmış bir doktor bulunmuyor.");
                }
                System.out.println("--------------------------------------------------\n");
            }

        } catch (SQLException e) {
            System.out.println("Bölüm doktorları listelenirken bir hata oluştu: " + e.getMessage());
        }
    }

    // UPDATE İşlemi (İsim ve Soyisim)
    public static void doktorAdSoyadGuncelle(int doktorId, String yeniAd, String yeniSoyad) {
        String query = "UPDATE doktor SET Ad = ?, Soyad = ? WHERE Doktor_ID = ?";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query)) {

            prs.setString(1, yeniAd);
            prs.setString(2, yeniSoyad);
            prs.setInt(3, doktorId);

            int etkilenenSatirSayisi = prs.executeUpdate();

            if (etkilenenSatirSayisi > 0) {
                System.out.println(doktorId + " numaralı doktorun adı '" + yeniAd + " " + yeniSoyad + "' olarak güncellendi.");
            } else {
                System.out.println("Hata: Sistemde " + doktorId + " numaralı bir doktor bulunamadı.");
            }

        } catch (SQLException e) {
            System.out.println("İsim bilgileri güncellenirken bir hata oluştu: " + e.getMessage());
        }
    }

    // UPDATE İşlemi (Uzmanlık)
    public static void doktorUzmanlikGuncelle(int doktorId, String yeniUzmanlik) {
        String query = "UPDATE doktor SET Uzmanlik = ? WHERE Doktor_ID = ?";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query)) {

            prs.setString(1, yeniUzmanlik);
            prs.setInt(2, doktorId);

            int etkilenenSatirSayisi = prs.executeUpdate();

            if (etkilenenSatirSayisi > 0) {
                System.out.println(doktorId + " numaralı doktorun uzmanlığı '" + yeniUzmanlik + "' olarak güncellendi.");
            } else {
                System.out.println("Hata: Sistemde " + doktorId + " numaralı bir doktor bulunamadı.");
            }

        } catch (SQLException e) {
            System.out.println("Uzmanlık güncellenirken bir hata oluştu: " + e.getMessage());
        }
    }

    // UPDATE İşlemi (Bölüm)
    public static void doktorBolumGuncelle(int doktorId, int yeniBolumId) {
        String query = "UPDATE doktor SET Bolum_ID = ? WHERE Doktor_ID = ?";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query)) {

            prs.setInt(1, yeniBolumId);
            prs.setInt(2, doktorId);

            int etkilenenSatirSayisi = prs.executeUpdate();

            if (etkilenenSatirSayisi > 0) {
                System.out.println(doktorId + " numaralı doktorun bölümü " + yeniBolumId + " olarak güncellendi.");
            } else {
                System.out.println("Hata: Sistemde " + doktorId + " numaralı bir doktor bulunamadı.");
            }

        } catch (SQLException e) {
            System.out.println("Doktorun bölümü değiştirilirken bir hata oluştu: " + e.getMessage());
        }
    }

    // UPDATE İşlemi (T.C. Kimlik)
    public static void doktorTcGuncelle(int doktorId, String yeniTc) {
        String query = "UPDATE doktor SET TC_Kimlik = ? WHERE Doktor_ID = ?";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query)) {

            prs.setString(1, yeniTc);
            prs.setInt(2, doktorId);

            int etkilenenSatirSayisi = prs.executeUpdate();

            if (etkilenenSatirSayisi > 0) {
                System.out.println(doktorId + " numaralı doktorun T.C. Kimlik numarası başarıyla güncellendi.");
            } else {
                System.out.println("Hata: Sistemde " + doktorId + " numaralı bir doktor bulunamadı.");
            }

        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry")) {
                System.out.println("Hata: Girdiğiniz T.C. Kimlik numarası (" + yeniTc + ") sistemdeki başka bir doktora ait.");
            } else {
                System.out.println("T.C. Kimlik güncellenirken bir hata oluştu: " + e.getMessage());
            }
        }
    }

    // DELETE İşlemi
    public static void doktorSil(int doktorId) {
        String query = "DELETE FROM doktor WHERE Doktor_ID = ?";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query)) {

            prs.setInt(1, doktorId);

            int etkilenenSatirSayisi = prs.executeUpdate();

            if (etkilenenSatirSayisi > 0) {
                System.out.println(doktorId + " numaralı doktor sistemden başarıyla silindi.");
            } else {
                System.out.println("Hata: Sistemde " + doktorId + " numaralı bir doktor bulunamadı.");
            }

        } catch (SQLException e) {
            System.out.println("Doktor silinirken bir hata oluştu: " + e.getMessage());
        }
    }

    /*
    // Test amaçlı main metodu
    public static void main(String[] args) {
        doktorEkle("Emin", "Güven", "Kardiyoloji", "19087042438", 1);
        doktorEkle("Murat", "Elevli", "Pediatri", "47216282530",4 );
        doktorlariListele();
    }
    */
   
}