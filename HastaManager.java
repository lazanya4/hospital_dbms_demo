import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Date;
import java.sql.SQLException;


public class HastaManager {

    // CREATE İşlemi
    public static void hastaEkle(String ad, String soyad, Date dogumTarihi, String cinsiyet, String tcKimlik, String telNo, String adres) {
        String query = "INSERT INTO hasta (Ad, Soyad, Dogum_Tarihi, Cinsiyet, TC_Kimlik, Telefon, Adres) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query)) {

                prs.setString(1, ad);
                prs.setString(2, soyad);
                prs.setDate(3, dogumTarihi);
                prs.setString(4, cinsiyet);
                prs.setString(5, tcKimlik);
                prs.setString(6, telNo);
                prs.setString(7, adres);

                prs.executeUpdate();
                System.out.println(ad + " " + soyad + " adlı hasta sisteme başarıyla eklendi.");

        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry")) {
                System.out.println("Hata: Bu T.C. Kimlik numarası (" + tcKimlik + ") ile sistemde zaten bir hasta kayıtlı.");
            } else {
                System.out.println("Hasta eklenirken bir hata oluştu: " + e.getMessage());
            }
        }
    }

    // READ İşlemi
    public static void hastaListele() {
        String query = "SELECT * FROM hasta";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query);
             ResultSet rs = prs.executeQuery()) {

                System.out.println("\n    HASTA KAYITLARI    ");
                while (rs.next()) {
                    int hastaId = rs.getInt("Hasta_ID");
                    String tcKimlik = rs.getString("TC_Kimlik");
                    String ad = rs.getString("Ad");
                    String soyad = rs.getString("Soyad");
                    Date dogumTarihi = rs.getDate("Dogum_Tarihi");
                    String cinsiyet = rs.getString("Cinsiyet");
                    String telNo = rs.getString("Telefon");
                    String adres = rs.getString("Adres");

                    System.out.println("ID: " + hastaId + " | TC: " + tcKimlik + " | Ad: " + ad + " | Soyad: " + soyad + " | Doğum Tarihi: " + dogumTarihi + " | Cinsiyet: " + cinsiyet + " | Tel. No: " + telNo + " | Adres: " + adres);
                }
                System.out.println("--------------------------\n");

        } catch (SQLException e) {
            System.out.println("Hastalar listelenirken bir hata oluştu: " + e.getMessage());
        }
    }

    // UPTADE İşlemi (İsim ve Soyisim)
    public static void hastaAdSoyadGuncelle(int hastaId, String yeniAd, String yeniSoyad) {
        String query = "UPDATE hasta SET Ad = ?, Soyad = ? WHERE Hasta_ID = ?";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query)) {

                prs.setString(1, yeniAd);
                prs.setString(2, yeniSoyad);
                prs.setInt(3, hastaId);

                int etkilenenSatirSayisi = prs.executeUpdate();

                if (etkilenenSatirSayisi > 0) {
                    System.out.println(hastaId + " numaralı hastanın adı '" + yeniAd + " " + yeniSoyad + "' olarak güncellendi.");
                } else {
                    System.out.println("Hata: Sistemde " + hastaId + " numaralı bir hasta bulunamadı.");
                }

        } catch (SQLException e) {
            System.out.println("İsim bilgileri güncellenirken bir hata oluştu: " + e.getMessage());
        }
    }

    // UPDATE İşlemi (Doğum Tarihi)
    public static void hastaDogumTarihiGuncelle(int hastaId, Date yeniDogumTarihi) {
        String query = "UPDATE hasta SET Dogum_Tarihi = ? WHERE Hasta_ID = ?";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query)) {

                prs.setDate(1, yeniDogumTarihi);
                prs.setInt(2, hastaId);

                int etkilenenSatirSayisi = prs.executeUpdate();

                if (etkilenenSatirSayisi > 0) {
                    System.out.println(hastaId + "numaralı hastanın doğum tarihi " + yeniDogumTarihi + " olarak güncellendi.");
                } else {
                    System.out.println("Hata: Sistemde " + hastaId + " numaralı bir hasta bulunamadı.");
                }

        } catch (SQLException e) {
            System.out.println("Doğum tarihi güncellenirken bir hata oluştu: " + e.getMessage());
        }
    }

    // UPDATE İşlemi (Cinsiyet)
    public static void hastaCinsiyetGuncelle(int hastaId, String yeniCinsiyet) {
        String query = "UPDATE hasta SET Cinsiyet = ? WHERE Hasta_ID = ?";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query)) {

                prs.setString(1, yeniCinsiyet);
                prs.setInt(2, hastaId);

                int etkilenenSatirSayisi = prs.executeUpdate();

                if (etkilenenSatirSayisi > 0) {
                    System.out.println(hastaId + "numaralı hastanın cinsiyeti " + yeniCinsiyet + " olarak güncellendi.");
                } else {
                    System.out.println("Hata: Sistemde " + hastaId + " numaralı bir hasta bulunamadı.");
                }

        } catch (SQLException e) {
            System.out.println("Cinsiyet güncellenirken bir hata oluştu: " + e.getMessage());
        }
    }

    // UPDATE İşlemi (Telefon)
    public static void hastaTelefonGuncelle(int hastaId, String yeniTelNo) {
        String query = "UPDATE hasta SET Telefon = ? WHERE Hasta_ID = ?";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query)) {

                prs.setString(1, yeniTelNo);
                prs.setInt(2, hastaId);

                int etkilenenSatirSayisi = prs.executeUpdate();

                if (etkilenenSatirSayisi > 0) {
                    System.out.println(hastaId + "numaralı hastanın telefon numarası " + yeniTelNo + " olarak güncellendi.");
                } else {
                    System.out.println("Hata: Sistemde " + hastaId + " numaralı bir hasta bulunamadı.");
                }

        } catch (SQLException e) {
            System.out.println("Telefon numarası güncellenirken bir hata oluştu: " + e.getMessage());
        }
    }

    // UPDATE İşlemi (Adres)
    public static void hastaAdresGuncelle(int hastaId, String yeniAdres) {
        String query = "UPDATE hasta SET Adres = ? WHERE Hasta_ID = ?";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query)) {

                prs.setString(1, yeniAdres);
                prs.setInt(2, hastaId);

                int etkilenenSatirSayisi = prs.executeUpdate();

                if (etkilenenSatirSayisi > 0) {
                    System.out.println(hastaId + "numaralı hastanın adresi '" + yeniAdres + "' olarak güncellendi.");
                } else {
                    System.out.println("Hata: Sistemde " + hastaId + " numaralı bir hasta bulunamadı.");
                }

        } catch (SQLException e) {
            System.out.println("Adres güncellenirken bir hata oluştu: " + e.getMessage());
        }
    }

    // UPDATE İşlemi (T.C. Kimlik)
    public static void hastaTcGuncelle(int hastaId, String yeniTc) {
        String query = "UPDATE hasta SET TC_Kimlik = ? WHERE Hasta_ID = ?";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query)) {

            prs.setString(1, yeniTc);
            prs.setInt(2, hastaId);

            int etkilenenSatirSayisi = prs.executeUpdate();

            if (etkilenenSatirSayisi > 0) {
                System.out.println(hastaId + " numaralı hastanın T.C. Kimlik numarası başarıyla güncellendi.");
            } else {
                System.out.println("Hata: Sistemde " + hastaId + " numaralı bir hasta bulunamadı.");
            }

        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry")) {
                System.out.println("Hata: Girdiğiniz T.C. Kimlik numarası (" + yeniTc + ") sistemdeki başka bir hastaya ait.");
            } else {
                System.out.println("T.C. Kimlik güncellenirken bir hata oluştu: " + e.getMessage());
            }
        }
    }

    // DELETE İşlemi
    public static void hastaSil(int hastaId) {
        String query = "DELETE FROM hasta WHERE Hasta_ID = ?";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query)) {

            prs.setInt(1, hastaId);

            int etkilenenSatirSayisi = prs.executeUpdate();

            if (etkilenenSatirSayisi > 0) {
                System.out.println(hastaId + " numaralı hasta sistemden başarıyla silindi.");
            } else {
                System.out.println("Hata: Sistemde " + hastaId + " numaralı bir hasta bulunamadı.");
            }

        } catch (SQLException e) {
            System.out.println("Hasta silinirken bir hata oluştu: " + e.getMessage());
        }
    }

    /*
    // Test amaçlı main metodu
    public static void main(String[] args) {
        hastaEkle("Yiğit Efe", "Demir", java.sql.Date.valueOf("2004-08-02"), "Erkek", "14438929246", "05132987465", "Keresteciler Sitesi Adnan Menderes Bulvarı No:33 Saray / KAZAN / ANKARA, 063154");
        hastaEkle("Orhan", "Demirel", java.sql.Date.valueOf("1965-04-16"), "Erkek", "13082465743", "02165421907", "Zühtüpaşa Mahallesi, Recep Peker Caddesi, Ülker Stadyumu Fenerbahçe Şükrü Saracoğlu Spor Kompleksi, No: 3/1 Maraton Girişi, Kızıltoprak, Kadıköy - İstanbul");
        hastaListele();
    }
    */

}