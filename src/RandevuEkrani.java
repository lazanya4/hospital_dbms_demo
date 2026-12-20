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
import java.sql.Time;

public class RandevuEkrani {

    public static void ekraniAc() {
        JFrame frame = new JFrame("Randevu Yönetim Sistemi");
        frame.setSize(850, 500);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        JPanel panelGirdi = new JPanel(new GridLayout(6, 2, 5, 5));

        JLabel lblSeciliId = new JLabel(" Seçili Randevu ID (Otomatik):");
        JTextField txtSeciliId = new JTextField();
        txtSeciliId.setEditable(false);

        JLabel lblHastaId = new JLabel(" Hasta ID:");
        JTextField txtHastaId = new JTextField();

        JLabel lblDoktorId = new JLabel(" Doktor ID:");
        JTextField txtDoktorId = new JTextField();

        JLabel lblTarih = new JLabel(" Tarih (YYYY-AA-GG):");
        JTextField txtTarih = new JTextField();

        JLabel lblSaat = new JLabel(" Saat (SS:DD:00):");
        JTextField txtSaat = new JTextField();

        JLabel lblDurum = new JLabel(" Durum:");
        String[] durumSecenekleri = {"Aktif", "Beklemede", "Tamamlandı", "İptal Edildi", "Gelmedi"};
        JComboBox<String> cbDurum = new JComboBox<>(durumSecenekleri);

        panelGirdi.add(lblSeciliId); panelGirdi.add(txtSeciliId);
        panelGirdi.add(lblHastaId);  panelGirdi.add(txtHastaId);
        panelGirdi.add(lblDoktorId); panelGirdi.add(txtDoktorId);
        panelGirdi.add(lblTarih);    panelGirdi.add(txtTarih);
        panelGirdi.add(lblSaat);     panelGirdi.add(txtSaat);
        panelGirdi.add(lblDurum);    panelGirdi.add(cbDurum);

        String[] kolonlar = {"Randevu ID", "Hasta ID", "Doktor ID", "Tarih", "Saat", "Durum"};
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
                    txtHastaId.setText(tabloModeli.getValueAt(seciliSatir, 1).toString());
                    txtDoktorId.setText(tabloModeli.getValueAt(seciliSatir, 2).toString());
                    txtTarih.setText(tabloModeli.getValueAt(seciliSatir, 3).toString());
                    txtSaat.setText(tabloModeli.getValueAt(seciliSatir, 4).toString());
                    
                    String durum = tabloModeli.getValueAt(seciliSatir, 5).toString();
                    cbDurum.setSelectedItem(durum);
                }
            }
        });

        JPanel panelButonlar = new JPanel(new FlowLayout());
        
        JButton btnEkle = new JButton("Yeni Randevu");
        JButton btnGuncelle = new JButton("Seçiliyi Güncelle");
        JButton btnSil = new JButton("Randevu İptal/Sil");
        JButton btnTemizle = new JButton("Kutuları Temizle");

        panelButonlar.add(btnEkle);
        panelButonlar.add(btnGuncelle);
        panelButonlar.add(btnSil);
        panelButonlar.add(btnTemizle);


        btnEkle.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    int hastaId = Integer.parseInt(txtHastaId.getText());
                    int doktorId = Integer.parseInt(txtDoktorId.getText());
                    Date tarih = Date.valueOf(txtTarih.getText());
                    Time saat = Time.valueOf(txtSaat.getText());
                    String durum = (String) cbDurum.getSelectedItem();

                    RandevuManager.randevuOlustur(hastaId, doktorId, tarih, saat, durum);

                    JOptionPane.showMessageDialog(frame, "Randevu başarıyla oluşturuldu!");
                    tabloyuYenile(tabloModeli);
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(frame, "Tarih/Saat formatı hatalı veya boş alan var!", "Hata", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnGuncelle.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String idStr = txtSeciliId.getText();
                if (idStr.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Lütfen güncellenecek randevuyu tablodan seçin!");
                    return;
                }

                try {
                    int randevuId = Integer.parseInt(idStr);
                    Date yeniTarih = Date.valueOf(txtTarih.getText());
                    Time yeniSaat = Time.valueOf(txtSaat.getText());
                    String yeniDurum = (String) cbDurum.getSelectedItem();

                    RandevuManager.randevuZamanGuncelle(randevuId, yeniTarih, yeniSaat);
                    RandevuManager.randevuDurumGuncelle(randevuId, yeniDurum);

                    JOptionPane.showMessageDialog(frame, "Randevu bilgileri başarıyla güncellendi!");
                    tabloyuYenile(tabloModeli);
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(frame, "Tarih veya saat formatı hatalı!", "Format Hatası", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnSil.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String idStr = txtSeciliId.getText();
                if (!idStr.isEmpty()) {
                    int onay = JOptionPane.showConfirmDialog(frame, "Bu randevuyu tamamen silmek istediğinize emin misiniz?", "Silme Onayı", JOptionPane.YES_NO_OPTION);
                    if (onay == JOptionPane.YES_OPTION) {
                        int randevuId = Integer.parseInt(idStr);
                        
                        RandevuManager.randevuSil(randevuId);
                        
                        JOptionPane.showMessageDialog(frame, "Randevu sistemden silindi!");
                        tabloyuYenile(tabloModeli);
                        btnTemizle.doClick();
                    }
                }
            }
        });

        btnTemizle.addActionListener(e -> {
            txtSeciliId.setText(""); txtHastaId.setText(""); txtDoktorId.setText("");
            txtTarih.setText(""); txtSaat.setText("");
            cbDurum.setSelectedIndex(0); // İlk seçeneğe ("Aktif") geri dönsün
            tablo.clearSelection();
        });

        frame.add(panelGirdi, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(panelButonlar, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    public static void tabloyuYenile(DefaultTableModel model) {
        model.setRowCount(0);
        String query = "SELECT * FROM randevu";

        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query);
             ResultSet rs = prs.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("Randevu_ID");
                int hastaId = rs.getInt("Hasta_ID");
                int doktorId = rs.getInt("Doktor_ID");
                Date tarih = rs.getDate("Tarih");
                Time saat = rs.getTime("Saat");
                String durum = rs.getString("Durum");

                model.addRow(new Object[]{id, hastaId, doktorId, tarih, saat, durum});
            }
        } catch (SQLException e) {
            System.out.println("Randevu tablosu yenilenirken hata oluştu: " + e.getMessage());
        }
    }
}