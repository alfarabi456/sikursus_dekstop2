
package view;

import dao.ProfileDAO;
import model.User;
import model.UserProfile;
import util.UserSession;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Path2D;
import java.io.File;
import java.sql.SQLException;
import java.util.Arrays;

public class ProfileFrame extends JFrame {

    static {
        util.Theme.install();
    }

    private final ProfileDAO dao = new ProfileDAO();
    private final User user;

    private JTextField txtNama;
    private JTextField txtEmail;
    private JTextField txtHp;
    private JTextField txtFoto;

    private JLabel lblPreview;

    private JPasswordField txtLama;
    private JPasswordField txtBaru;
    private JPasswordField txtKonfirmasi;

    private boolean lamaTerlihat;
    private boolean baruTerlihat;
    private boolean konfirmasiTerlihat;

    public ProfileFrame() {
        user = UserSession.getCurrentUser();

        if (user == null) {
            JOptionPane.showMessageDialog(
                    null,
                    "Silakan login terlebih dahulu."
            );
            dispose();
            return;
        }

        setTitle("Profil Pengguna");
        setSize(750, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        util.Theme.fadeOnFirstShow(this);

        buildUI();
        loadProfile();
    }

    private void buildUI() {
        JPanel utama = new JPanel();
        utama.setLayout(new BoxLayout(utama, BoxLayout.Y_AXIS));
        utama.setBorder(new EmptyBorder(20, 25, 20, 25));
        utama.setBackground(util.Theme.BG);

        JLabel judul = new JLabel("PROFIL PENGGUNA");
        judul.setFont(new Font(util.Theme.FONT_FAMILY, Font.BOLD, 23));
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);

        utama.add(judul);
        utama.add(Box.createVerticalStrut(18));

        // INFORMASI AKUN
        JPanel panelAkun = panel("Informasi Akun");

        JLabel lblUsername = new JLabel(user.getUsername());
        lblUsername.setFont(new Font(util.Theme.FONT_FAMILY, Font.PLAIN, 14));

        panelAkun.add(row("Username", lblUsername));

        utama.add(panelAkun);
        utama.add(Box.createVerticalStrut(15));

        // EDIT PROFIL
        JPanel panelProfil = panel("Edit Profil");

        txtNama = new JTextField(25);
        txtEmail = new JTextField(25);
        txtHp = new JTextField(25);
        txtFoto = new JTextField(18);
        txtFoto.setEditable(false);

        JButton btnPilihFoto = new JButton("Pilih Foto");
        btnPilihFoto.addActionListener(e -> pilihFoto());

        JPanel panelFoto = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panelFoto.setOpaque(false);
        panelFoto.add(txtFoto);
        panelFoto.add(btnPilihFoto);

        lblPreview = new JLabel("Belum ada foto", SwingConstants.CENTER);
        lblPreview.setPreferredSize(new Dimension(120, 120));
        lblPreview.setBorder(BorderFactory.createLineBorder(util.Theme.BORDER.darker()));
        lblPreview.setOpaque(true);
        lblPreview.setBackground(util.Theme.SURFACE);

        panelProfil.add(row("Nama Lengkap", txtNama));
        panelProfil.add(row("Email", txtEmail));
        panelProfil.add(row("Nomor HP", txtHp));
        panelProfil.add(row("Foto Profil", panelFoto));
        panelProfil.add(row("Preview Foto", lblPreview));

        JButton btnSimpan = new JButton("Simpan Profil");
        btnSimpan.addActionListener(e -> simpanProfil());

        JPanel tombolProfil = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombolProfil.setOpaque(false);
        tombolProfil.add(btnSimpan);

        panelProfil.add(tombolProfil);

        utama.add(panelProfil);
        utama.add(Box.createVerticalStrut(15));

        // GANTI PASSWORD
        JPanel panelPassword = panel("Ganti Password");

        txtLama = new JPasswordField(20);
        txtBaru = new JPasswordField(20);
        txtKonfirmasi = new JPasswordField(20);

        panelPassword.add(row(
                "Password Lama",
                buatPanelPassword(txtLama, () -> lamaTerlihat,
                        v -> lamaTerlihat = v)
        ));

        panelPassword.add(row(
                "Password Baru",
                buatPanelPassword(txtBaru, () -> baruTerlihat,
                        v -> baruTerlihat = v)
        ));

        panelPassword.add(row(
                "Konfirmasi Password",
                buatPanelPassword(txtKonfirmasi, () -> konfirmasiTerlihat,
                        v -> konfirmasiTerlihat = v)
        ));

        JButton btnGantiPassword = new JButton("Ganti Password");
        btnGantiPassword.addActionListener(e -> gantiPassword());

        JPanel tombolPassword = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombolPassword.setOpaque(false);
        tombolPassword.add(btnGantiPassword);

        panelPassword.add(tombolPassword);

        utama.add(panelPassword);

        JScrollPane scroll = new JScrollPane(utama);
        scroll.setBorder(null);
        setContentPane(scroll);
    }

    private JPanel panel(String judul) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(util.Theme.SURFACE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(judul),
                new EmptyBorder(10, 12, 10, 12)
        ));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    private JPanel row(String label, Component komponen) {
        JPanel p = new JPanel(new BorderLayout(15, 5));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(6, 3, 6, 3));

        JLabel lbl = new JLabel(label);
        lbl.setPreferredSize(new Dimension(155, 28));

        p.add(lbl, BorderLayout.WEST);
        p.add(komponen, BorderLayout.CENTER);
        return p;
    }

    private JPanel buatPanelPassword(
            JPasswordField field,
            java.util.function.Supplier<Boolean> status,
            java.util.function.Consumer<Boolean> ubahStatus
    ) {
        JPanel p = new JPanel(new BorderLayout(5, 0));
        p.setOpaque(false);

        JButton btnMata = new JButton(new CatEyeIcon(false));
        btnMata.setToolTipText("Tampilkan password");
        btnMata.putClientProperty(util.ModernButtonUI.FLAT, true);
        btnMata.setFocusable(false);
        btnMata.setPreferredSize(new Dimension(42, 30));

        btnMata.addActionListener(e -> {
            boolean terlihat = !status.get();

            ubahStatus.accept(terlihat);
            field.setEchoChar(terlihat ? (char) 0 : '\u2022');

            btnMata.setIcon(new CatEyeIcon(terlihat));
            btnMata.setToolTipText(
                    terlihat ? "Sembunyikan password" : "Tampilkan password"
            );
        });

        p.add(field, BorderLayout.CENTER);
        p.add(btnMata, BorderLayout.EAST);

        return p;
    }

    private void loadProfile() {
        try {
            UserProfile profile = dao.getByUserId(user.getIdUser());

            if (profile != null) {
                txtNama.setText(profile.getNamaLengkap());
                txtEmail.setText(profile.getEmail());
                txtHp.setText(profile.getNoHp());
                txtFoto.setText(profile.getFotoProfil());

                updatePreview();
            }

        } catch (SQLException e) {
            error("Gagal memuat profil: " + e.getMessage());
        }
    }

    private void pilihFoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Foto Profil");

        int hasil = chooser.showOpenDialog(this);

        if (hasil == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            txtFoto.setText(file.getAbsolutePath());
            updatePreview();
        }
    }

    private void updatePreview() {
        String lokasi = txtFoto.getText().trim();

        if (lokasi.isEmpty()) {
            lblPreview.setIcon(null);
            lblPreview.setText("Belum ada foto");
            return;
        }

        ImageIcon icon = new ImageIcon(lokasi);

        if (icon.getIconWidth() <= 0) {
            lblPreview.setIcon(null);
            lblPreview.setText("Foto tidak ditemukan");
            return;
        }

        Image gambar = icon.getImage().getScaledInstance(
                110, 110, Image.SCALE_SMOOTH
        );

        lblPreview.setText("");
        lblPreview.setIcon(new ImageIcon(gambar));
    }

    private void simpanProfil() {
        String nama = txtNama.getText().trim();
        String email = txtEmail.getText().trim();
        String hp = txtHp.getText().trim();
        String foto = txtFoto.getText().trim();

        if (nama.isEmpty()) {
            error("Nama lengkap tidak boleh kosong.");
            txtNama.requestFocus();
            return;
        }

        try {
            boolean berhasil = dao.updateProfile(
                    user.getIdUser(),
                    nama,
                    email,
                    hp,
                    foto
            );

            if (berhasil) {
                JOptionPane.showMessageDialog(
                        this,
                        "Profil berhasil diperbarui."
                );
            } else {
                error("Profil gagal diperbarui.");
            }

        } catch (SQLException e) {
            error("Gagal menyimpan profil: " + e.getMessage());
        }
    }

    private void gantiPassword() {
        char[] lama = txtLama.getPassword();
        char[] baru = txtBaru.getPassword();
        char[] konfirmasi = txtKonfirmasi.getPassword();

        try {
            if (lama.length == 0 || baru.length == 0
                    || konfirmasi.length == 0) {
                error("Semua kolom password wajib diisi.");
                return;
            }

            if (!Arrays.equals(baru, konfirmasi)) {
                error("Konfirmasi password tidak sama.");
                return;
            }

            if (Arrays.equals(lama, baru)) {
                error("Password baru tidak boleh sama dengan password lama.");
                return;
            }

            boolean berhasil = dao.changePassword(
                    user.getIdUser(),
                    lama,
                    baru
            );

            if (berhasil) {
                JOptionPane.showMessageDialog(
                        this,
                        "Password berhasil diganti."
                );

                txtLama.setText("");
                txtBaru.setText("");
                txtKonfirmasi.setText("");

                lamaTerlihat = false;
                baruTerlihat = false;
                konfirmasiTerlihat = false;

                txtLama.setEchoChar('\u2022');
                txtBaru.setEchoChar('\u2022');
                txtKonfirmasi.setEchoChar('\u2022');

            } else {
                error("Password lama salah atau password gagal diperbarui.");
            }

        } catch (SQLException e) {
            error("Gagal mengganti password: " + e.getMessage());

        } finally {
            Arrays.fill(lama, '\0');
            Arrays.fill(baru, '\0');
            Arrays.fill(konfirmasi, '\0');
        }
    }

    private void error(String pesan) {
        JOptionPane.showMessageDialog(
                this,
                pesan,
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
        );
    }

    // Ikon mata bergaya mata kucing
    private static class CatEyeIcon implements Icon {

        private final boolean terbuka;

        CatEyeIcon(boolean terbuka) {
            this.terbuka = terbuka;
        }

        @Override
        public int getIconWidth() {
            return 25;
        }

        @Override
        public int getIconHeight() {
            return 20;
        }

        @Override
        public void paintIcon(
                Component c,
                Graphics g,
                int x,
                int y
        ) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(util.Theme.MUTED);
            g2.setStroke(new BasicStroke(1.8f));

            if (terbuka) {
                Path2D mata = new Path2D.Double();
                mata.moveTo(x + 2, y + 10);
                mata.curveTo(x + 7, y + 1, x + 18, y + 1, x + 23, y + 10);
                mata.curveTo(x + 18, y + 19, x + 7, y + 19, x + 2, y + 10);
                g2.draw(mata);

                g2.fillOval(x + 10, y + 5, 5, 10);
            } else {
                Path2D mataTertutup = new Path2D.Double();
                mataTertutup.moveTo(x + 2, y + 11);
                mataTertutup.curveTo(x + 8, y + 5, x + 17, y + 5, x + 23, y + 11);
                g2.draw(mataTertutup);

                g2.drawLine(x + 5, y + 15, x + 2, y + 18);
                g2.drawLine(x + 20, y + 15, x + 23, y + 18);
            }

            g2.dispose();
        }
    }
}
