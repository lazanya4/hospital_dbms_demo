import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DoktorEkrani {

    public static void ekraniAc() {
        JFrame frame = new JFrame("Doktor Yönetimi");
        frame.setSize(800, 550);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        JPanel panelGirdi = new JPanel(new GridLayout(6, 2, 5, 5));
        
        JLabel lblSeciliId = new JLabel(" Seçili ID (Otomatik):");
        JTextField txtSeciliId = new JTextField();
        txtSeciliId.setEditable(false);

        JLabel lblAd = new JLabel(" Doktor Adı:");
        JTextField txtAd = new JTextField();

        JLabel lblSoyad = new JLabel(" Doktor Soyadı:");
        JTextField txtSoyad = new JTextField();

        JLabel lblUzmanlik = new JLabel(" Uzmanlık Alanı:");
        JTextField txtUzmanlik = new JTextField();

        JLabel lblTc = new JLabel(" T.C. Kimlik No:");
        JTextField txtTc = new JTextField();

        JLabel lblBolumId = new JLabel(" Bağlı Olduğu Bölüm ID:");
        JTextField txtBolumId = new JTextField();

        panelGirdi.add(lblSeciliId); panelGirdi.add(txtSeciliId);
        panelGirdi.add(lblAd);       panelGirdi.add(txtAd);
        panelGirdi.add(lblSoyad);    panelGirdi.add(txtSoyad);
        panelGirdi.add(lblUzmanlik); panelGirdi.add(txtUzmanlik);
        panelGirdi.add(lblTc);       panelGirdi.add(txtTc);
        panelGirdi.add(lblBolumId);  panelGirdi.add(txtBolumId);

        String[] kolonlar = {"ID", "Ad", "Soyad", "Uzmanlık", "T.C. Kimlik", "Bölüm ID"};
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
                    txtAd.setText(tabloModeli.getValueAt(seciliSatir, 1).toString());
                    txtSoyad.setText(tabloModeli.getValueAt(seciliSatir, 2).toString());
                    txtUzmanlik.setText(tabloModeli.getValueAt(seciliSatir, 3).toString());
                    txtTc.setText(tabloModeli.getValueAt(seciliSatir, 4).toString());
                    txtBolumId.setText(tabloModeli.getValueAt(seciliSatir, 5).toString());
                }
            }
        });

        JPanel panelButonlar = new JPanel(new FlowLayout());
        
        JButton btnEkle = new JButton("Ekle");
        JButton btnGuncelle = new JButton("Güncelle");
        JButton btnSil = new JButton("Sil");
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
                    String uzmanlik = txtUzmanlik.getText();
                    String tc = txtTc.getText();
                    int bolumId = Integer.parseInt(txtBolumId.getText());

                    if (!ad.isEmpty() && !soyad.isEmpty() && !tc.isEmpty()) {
                        DoktorManager.doktorEkle(ad, soyad, uzmanlik, tc, bolumId);
                        JOptionPane.showMessageDialog(frame, "Doktor başarıyla eklendi!");
                        tabloyuYenile(tabloModeli);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame, "Bölüm ID sadece rakam olmalıdır!", "Hata", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnGuncelle.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String idStr = txtSeciliId.getText();
                if (idStr.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Lütfen güncellenecek doktoru tablodan seçin!");
                    return;
                }

                try {
                    int doktorId = Integer.parseInt(idStr);
                    String yeniAd = txtAd.getText();
                    String yeniSoyad = txtSoyad.getText();
                    String yeniUzmanlik = txtUzmanlik.getText();
                    String yeniTc = txtTc.getText();
                    int yeniBolumId = Integer.parseInt(txtBolumId.getText());

                    DoktorManager.doktorAdSoyadGuncelle(doktorId, yeniAd, yeniSoyad);
                    DoktorManager.doktorUzmanlikGuncelle(doktorId, yeniUzmanlik);
                    DoktorManager.doktorTcGuncelle(doktorId, yeniTc);
                    DoktorManager.doktorBolumGuncelle(doktorId, yeniBolumId);

                    JOptionPane.showMessageDialog(frame, "Doktor bilgileri başarıyla güncellendi!");
                    tabloyuYenile(tabloModeli);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame, "Bölüm ID sadece rakam olmalıdır!", "Hata", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnSil.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String idStr = txtSeciliId.getText();
                if (!idStr.isEmpty()) {
                    int onay = JOptionPane.showConfirmDialog(frame, "Bu doktoru sistemden silmek istediğinize emin misiniz?", "Onay", JOptionPane.YES_NO_OPTION);
                    if (onay == JOptionPane.YES_OPTION) {
                        int doktorId = Integer.parseInt(idStr);
                        DoktorManager.doktorSil(doktorId);
                        JOptionPane.showMessageDialog(frame, "Doktor silindi!");
                        tabloyuYenile(tabloModeli);
                        btnTemizle.doClick();
                    }
                }
            }
        });

        btnTemizle.addActionListener(e -> {
            txtSeciliId.setText(""); txtAd.setText(""); txtSoyad.setText(""); 
            txtUzmanlik.setText(""); txtTc.setText(""); txtBolumId.setText("");
            tablo.clearSelection();
        });

        frame.add(panelGirdi, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(panelButonlar, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    public static void tabloyuYenile(DefaultTableModel model) {
        model.setRowCount(0);
        String query = "SELECT * FROM doktor";
        
        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query);
             ResultSet rs = prs.executeQuery()) {
             
             while (rs.next()) {
                 int id = rs.getInt("Doktor_ID");
                 String ad = rs.getString("Ad");
                 String soyad = rs.getString("Soyad");
                 String uzmanlik = rs.getString("Uzmanlik");
                 String tc = rs.getString("TC_Kimlik");
                 int bolumId = rs.getInt("Bolum_ID");
                 
                 model.addRow(new Object[]{id, ad, soyad, uzmanlik, tc, bolumId});
             }
        } catch (SQLException e) {
             System.out.println("Doktor tablosu yenilenirken hata: " + e.getMessage());
        }
    }
}