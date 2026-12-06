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

public class BolumEkrani {

    public static void ekraniAc() {
        JFrame frame = new JFrame("Bölüm Yönetimi");
        frame.setSize(600, 450);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        JPanel panelGirdi = new JPanel(new GridLayout(3, 2, 5, 5));
        
        JLabel lblAd = new JLabel(" Bölüm Adı:");
        JTextField txtAd = new JTextField();
        
        JLabel lblNumara = new JLabel(" Dahili Numara:");
        JTextField txtNumara = new JTextField();

        JLabel lblSeciliId = new JLabel(" Seçili ID (Otomatik):");
        JTextField txtSeciliId = new JTextField();
        txtSeciliId.setEditable(false);

        panelGirdi.add(lblSeciliId); panelGirdi.add(txtSeciliId);
        panelGirdi.add(lblAd);       panelGirdi.add(txtAd);
        panelGirdi.add(lblNumara);   panelGirdi.add(txtNumara);

        String[] kolonlar = {"Bölüm ID", "Bölüm Adı", "Dahili Numara"};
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
                    txtNumara.setText(tabloModeli.getValueAt(seciliSatir, 2).toString());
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
                String ad = txtAd.getText();
                String numara = txtNumara.getText();
                if (!ad.isEmpty() && !numara.isEmpty()) {
                    BolumManager.bolumEkle(ad, numara);
                    JOptionPane.showMessageDialog(frame, "Bölüm eklendi!");
                    tabloyuYenile(tabloModeli);
                }
            }
        });

        btnGuncelle.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String idStr = txtSeciliId.getText();
                
                if (idStr.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Lütfen tablodan güncellenecek bir bölüm seçin!");
                    return;
                }

                int bolumId = Integer.parseInt(idStr);
                String yeniAd = txtAd.getText();
                String yeniNumara = txtNumara.getText();

                BolumManager.bolumAdiGuncelle(bolumId, yeniAd);
                BolumManager.bolumTelGuncelle(bolumId, yeniNumara);

                JOptionPane.showMessageDialog(frame, "Bölüm bilgileri başarıyla güncellendi!");
                tabloyuYenile(tabloModeli);
            }
        });

        btnSil.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String idStr = txtSeciliId.getText();
                if (!idStr.isEmpty()) {
                    int onay = JOptionPane.showConfirmDialog(frame, "Bu bölümü silmek istediğinize emin misiniz?", "Silme Onayı", JOptionPane.YES_NO_OPTION);
                    if (onay == JOptionPane.YES_OPTION) {
                        BolumManager.bolumSil(Integer.parseInt(idStr));
                        JOptionPane.showMessageDialog(frame, "Bölüm silindi!");
                        tabloyuYenile(tabloModeli);
                        txtSeciliId.setText(""); txtAd.setText(""); txtNumara.setText("");
                    }
                }
            }
        });

        btnTemizle.addActionListener(e -> {
            txtSeciliId.setText(""); txtAd.setText(""); txtNumara.setText("");
            tablo.clearSelection();
        });

        frame.add(panelGirdi, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(panelButonlar, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    public static void tabloyuYenile(DefaultTableModel model) {
        model.setRowCount(0);
        String query = "SELECT * FROM bolum";
        
        try (Connection baglanti = DatabaseConnection.getConnection();
             PreparedStatement prs = baglanti.prepareStatement(query);
             ResultSet rs = prs.executeQuery()) {
             
             while (rs.next()) {
                 int id = rs.getInt("Bolum_ID");
                 String ad = rs.getString("Bolum_Adi");
                 String numara = rs.getString("Dahili_Telefon"); 
                 
                 model.addRow(new Object[]{id, ad, numara});
             }
        } catch (SQLException e) {
             System.out.println("Tablo yenilenirken hata: " + e.getMessage());
        }
    }
}