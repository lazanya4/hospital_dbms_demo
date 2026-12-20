import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class HastaEkrani {

    public static void ekraniAc() {
        JFrame frame = new JFrame("Hasta Yönetimi");
        frame.setSize(900, 600);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        JPanel panelGirdi = new JPanel(new GridLayout(8, 2, 5, 5));

        JLabel lblSeciliId = new JLabel(" Seçili Hasta ID (Otomatik):");
        JTextField txtSeciliId = new JTextField();
        txtSeciliId.setEditable(false);

        JLabel lblAd = new JLabel(" Hasta Adı:");
        JTextField txtAd = new JTextField();

        JLabel lblSoyad = new JLabel(" Hasta Soyadı:");
        JTextField txtSoyad = new JTextField();

        JLabel lblTc = new JLabel(" T.C. Kimlik No:");
        JTextField txtTc = new JTextField();

        JLabel lblDogumTarihi = new JLabel(" Doğum Tarihi (YYYY-AA-GG):");
        JTextField txtDogumTarihi = new JTextField();

        JLabel lblCinsiyet = new JLabel(" Cinsiyet:");
        JTextField txtCinsiyet = new JTextField();

        JLabel lblTelefon = new JLabel(" Telefon:");
        JTextField txtTelefon = new JTextField();

        JLabel lblAdres = new JLabel(" Adres:");
        JTextField txtAdres = new JTextField();

        panelGirdi.add(lblSeciliId);   panelGirdi.add(txtSeciliId);
        panelGirdi.add(lblAd);         panelGirdi.add(txtAd);
        panelGirdi.add(lblSoyad);      panelGirdi.add(txtSoyad);
        panelGirdi.add(lblTc);         panelGirdi.add(txtTc);
        panelGirdi.add(lblDogumTarihi);panelGirdi.add(txtDogumTarihi);
        panelGirdi.add(lblCinsiyet);   panelGirdi.add(txtCinsiyet);
        panelGirdi.add(lblTelefon);    panelGirdi.add(txtTelefon);
        panelGirdi.add(lblAdres);      panelGirdi.add(txtAdres);

        String[] kolonlar = {"ID", "T.C. Kimlik", "Ad", "Soyad", "Doğum Tarihi", "Cinsiyet", "Telefon", "Adres"};
        DefaultTableModel tabloModeli = new DefaultTableModel(kolonlar, 0);
        JTable tablo = new JTable(tabloModeli);
        JScrollPane scrollPane = new JScrollPane(tablo);

        tabloyuYenile(tabloModeli);

        tablo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int seciliSatir = tablo.getSelectedRow();
                if (seciliSatir != -1) {
                    txtSeciliId.setText(tabloModeli.getValueAt(seciliSatir, 0).toString());
                    txtTc.setText(tabloModeli.getValueAt(seciliSatir, 1).toString());
                    txtAd.setText(tabloModeli.getValueAt(seciliSatir, 2).toString());
                    txtSoyad.setText(tabloModeli.getValueAt(seciliSatir, 3).toString());
                    txtDogumTarihi.setText(tabloModeli.getValueAt(seciliSatir, 4).toString());
                    txtCinsiyet.setText(tabloModeli.getValueAt(seciliSatir, 5).toString());
                    txtTelefon.setText(tabloModeli.getValueAt(seciliSatir, 6).toString());
                    txtAdres.setText(tabloModeli.getValueAt(seciliSatir, 7).toString());
                }
            }
        });

        JPanel panelButonlar = new JPanel(new FlowLayout());
        JButton btnEkle = new JButton("Hasta Kaydet");
        JButton btnGuncelle = new JButton("Bilgileri Güncelle");
        JButton btnSil = new JButton("Kayıt Sil");
        JButton btnTemizle = new JButton("Kutuları Temizle");

        panelButonlar.add(btnEkle);
        panelButonlar.add(btnGuncelle);
        panelButonlar.add(btnSil);
        panelButonlar.add(btnTemizle);

        btnEkle.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    String ad = txtAd.getText();
                    String soyad = txtSoyad.getText();
                    String tc = txtTc.getText();
                    Date dogum = Date.valueOf(txtDogumTarihi.getText());
                    String cinsiyet = txtCinsiyet.getText();
                    String tel = txtTelefon.getText();
                    String adres = txtAdres.getText();

                    if (!ad.isEmpty() && !soyad.isEmpty() && !tc.isEmpty()) {
                        HastaManager.hastaEkle(ad, soyad, dogum, cinsiyet, tc, tel, adres);
                        JOptionPane.showMessageDialog(frame, "Hasta başarıyla kaydedildi!");
                        tabloyuYenile(tabloModeli);
                    }
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(frame, "Tarih formatı YYYY-AA-GG şeklinde olmalıdır!", "Hata", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnGuncelle.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String idStr = txtSeciliId.getText();
                if (idStr.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Lütfen tablodan güncellenecek hastayı seçin!");
                    return;
                }

                try {
                    int hastaId = Integer.parseInt(idStr);
                    String yeniAd = txtAd.getText();
                    String yeniSoyad = txtSoyad.getText();
                    String yeniTc = txtTc.getText();
                    Date yeniDogum = Date.valueOf(txtDogumTarihi.getText());
                    String yeniCinsiyet = txtCinsiyet.getText();
                    String yeniTel = txtTelefon.getText();
                    String yeniAdres = txtAdres.getText();

                    HastaManager.hastaAdSoyadGuncelle(hastaId, yeniAd, yeniSoyad);
                    HastaManager.hastaDogumTarihiGuncelle(hastaId, yeniDogum);
                    HastaManager.hastaCinsiyetGuncelle(hastaId, yeniCinsiyet);
                    HastaManager.hastaTelefonGuncelle(hastaId, yeniTel);
                    HastaManager.hastaAdresGuncelle(hastaId, yeniAdres);
                    HastaManager.hastaTcGuncelle(hastaId, yeniTc);

                    JOptionPane.showMessageDialog(frame, "Hasta verileri başarıyla güncellendi!");
                    tabloyuYenile(tabloModeli);
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(frame, "Tarih formatı YYYY-AA-GG olmalıdır!", "Hata", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnSil.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String idStr = txtSeciliId.getText();
                if (!idStr.isEmpty()) {
                    int onay = JOptionPane.showConfirmDialog(frame, "Bu hastanın kaydını silmek istediğinize emin misiniz?", "Silme Onayı", JOptionPane.YES_NO_OPTION);
                    if (onay == JOptionPane.YES_OPTION) {
                        HastaManager.hastaSil(Integer.parseInt(idStr));
                        JOptionPane.showMessageDialog(frame, "Hasta kaydı silindi!");
                        tabloyuYenile(tabloModeli);
                        btnTemizle.doClick();
                    }
                }
            }
        });

        btnTemizle.addActionListener(e -> {
            txtSeciliId.setText(""); txtAd.setText(""); txtSoyad.setText(""); txtTc.setText("");
            txtDogumTarihi.setText(""); txtCinsiyet.setText(""); txtTelefon.setText(""); txtAdres.setText("");
            tablo.clearSelection();
        });

        frame.add(panelGirdi, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(panelButonlar, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    public static void tabloyuYenile(DefaultTableModel model) {
        model.setRowCount(0);
        String query = "SELECT * FROM hasta";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query);
             ResultSet rs = prs.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("Hasta_ID");
                String tc = rs.getString("TC_Kimlik");
                String ad = rs.getString("Ad");
                String soyad = rs.getString("Soyad");
                Date dogum = rs.getDate("Dogum_Tarihi");
                String cinsiyet = rs.getString("Cinsiyet");
                String tel = rs.getString("Telefon");
                String adres = rs.getString("Adres");

                model.addRow(new Object[]{id, tc, ad, soyad, dogum, cinsiyet, tel, adres});
            }
        } catch (SQLException e) {
            System.out.println("Hasta tablosu yenilenirken hata oluştu: " + e.getMessage());
        }
    }
}