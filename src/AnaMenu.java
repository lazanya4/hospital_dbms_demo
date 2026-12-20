import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AnaMenu {

    public static void ekranıOlustur() {
        JFrame pencere = new JFrame("Hastane Yönetim Sistemi - Ana Menü");
        pencere.setSize(400, 300);
        pencere.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pencere.setLocationRelativeTo(null);

        pencere.setLayout(new GridLayout(4, 1, 10, 10));

        JButton btnBolumler = new JButton("Bölüm Yönetimi");
        JButton btnDoktorlar = new JButton("Doktor Yönetimi");
        JButton btnHastalar = new JButton("Hasta Yönetimi");
        JButton btnRandevular = new JButton("Randevu Sistemi");

        pencere.add(btnBolumler);
        pencere.add(btnDoktorlar);
        pencere.add(btnHastalar);
        pencere.add(btnRandevular);

        btnBolumler.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                BolumEkrani.ekraniAc();
            }
        });

        btnDoktorlar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                DoktorEkrani.ekraniAc();
            }
        });

        btnHastalar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                HastaEkrani.ekraniAc();
            }
        });

        btnRandevular.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                RandevuEkrani.ekraniAc();
            }
        });

        pencere.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                ekranıOlustur();
            }
        });
    }
}