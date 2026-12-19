import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BarangGUI extends JFrame {
    private JTextField tfNama, tfHarga, tfCari;
    private JButton btnAdd, btnUpdate, btnDelete, btnRefresh, btnCari;
    private JCheckBox chkSafeMode;
    private JLabel lblStatus;
    private JTable tbl;
    private DefaultTableModel model;

    private final BarangDAO dao = new BarangDAO();

    public BarangGUI() {
        super("Data Barang - JDBC + Thread + SQL Injection");

        JPanel northPanel = new JPanel(new GridLayout(2, 1, 5, 5));

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tfNama = new JTextField(14);
        tfHarga = new JTextField(8);
        btnAdd = new JButton("Add");
        btnUpdate = new JButton("Update");
        inputPanel.add(new JLabel("Nama Barang:"));
        inputPanel.add(tfNama);
        inputPanel.add(new JLabel("Harga/Unit:"));
        inputPanel.add(tfHarga);
        inputPanel.add(btnAdd);
        inputPanel.add(btnUpdate);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tfCari = new JTextField(16);
        btnCari = new JButton("Cari");
        chkSafeMode = new JCheckBox("Aman (PreparedStatement)", true);
        searchPanel.add(new JLabel("Cari Nama:"));
        searchPanel.add(tfCari);
        searchPanel.add(btnCari);
        searchPanel.add(chkSafeMode);

        northPanel.add(inputPanel);
        northPanel.add(searchPanel);

        model = new DefaultTableModel(new String[]{"ID", "Nama Barang", "Harga / Unit"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tbl = new JTable(model);

        tbl.getSelectionModel().addListSelectionListener(e -> {
            int row = tbl.getSelectedRow();
            if (!e.getValueIsAdjusting() && row != -1) {
                tfNama.setText(model.getValueAt(row, 1).toString());
                tfHarga.setText(model.getValueAt(row, 2).toString());
            }
        });

        JPanel bottomPanel = new JPanel(new BorderLayout());
        JPanel btnBottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnDelete = new JButton("Delete");
        btnRefresh = new JButton("Refresh");
        btnBottom.add(btnDelete);
        btnBottom.add(btnRefresh);

        lblStatus = new JLabel("Status: Ready  ");
        bottomPanel.add(btnBottom, BorderLayout.WEST);
        bottomPanel.add(lblStatus, BorderLayout.EAST);

        add(northPanel, BorderLayout.NORTH);
        add(new JScrollPane(tbl), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addBarang());
        btnUpdate.addActionListener(e -> updateBarang());
        btnDelete.addActionListener(e -> deleteBarang());
        btnRefresh.addActionListener(e -> loadBarang());
        btnCari.addActionListener(e -> searchBarang());

        setSize(640, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        loadBarang();
    }

    private void setBusy(boolean busy, String statusText) {
        btnAdd.setEnabled(!busy);
        btnUpdate.setEnabled(!busy);
        btnDelete.setEnabled(!busy);
        btnRefresh.setEnabled(!busy);
        btnCari.setEnabled(!busy);
        lblStatus.setText("Status: " + statusText + "  ");
    }

    private void updateTable(List<Barang> list) {
        model.setRowCount(0);
        for (Barang b : list) {
            model.addRow(new Object[]{b.getId(), b.getNama(), b.getHarga()});
        }
    }

    private void loadBarang() {
        setBusy(true, "Loading...");

        new Thread(() -> {
            try {
                List<Barang> list = dao.getAll();
                SwingUtilities.invokeLater(() -> {
                    updateTable(list);
                    setBusy(false, "Loaded (" + list.size() + " data)");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Error");
                    JOptionPane.showMessageDialog(this, "Error load data: " + ex.getMessage());
                });
            }
        }).start();
    }

    private void addBarang() {
        String nama = tfNama.getText().trim();
        String hargaText = tfHarga.getText().trim();
        if (nama.isEmpty() || hargaText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama dan Harga wajib diisi!");
            return;
        }

        int harga;
        try {
            harga = Integer.parseInt(hargaText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga harus berupa angka!");
            return;
        }

        setBusy(true, "Saving...");

        new Thread(() -> {
            try {
                Thread.sleep(600);
                dao.insert(new Barang(0, nama, harga));
                List<Barang> list = dao.getAll();

                SwingUtilities.invokeLater(() -> {
                    updateTable(list);
                    tfNama.setText("");
                    tfHarga.setText("");
                    setBusy(false, "Saved!");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Error");
                    JOptionPane.showMessageDialog(this, "Error tambah data: " + ex.getMessage());
                });
            }
        }).start();
    }

    private void updateBarang() {
        int row = tbl.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris di tabel yang ingin di-update!");
            return;
        }

        int id = (int) model.getValueAt(row, 0);
        String nama = tfNama.getText().trim();
        int harga;
        try {
            harga = Integer.parseInt(tfHarga.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga harus berupa angka!");
            return;
        }

        setBusy(true, "Updating...");

        new Thread(() -> {
            try {
                Thread.sleep(600);
                dao.update(new Barang(id, nama, harga));
                List<Barang> list = dao.getAll();

                SwingUtilities.invokeLater(() -> {
                    updateTable(list);
                    setBusy(false, "Updated!");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Error");
                    JOptionPane.showMessageDialog(this, "Error update data: " + ex.getMessage());
                });
            }
        }).start();
    }

    private void deleteBarang() {
        int row = tbl.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris di tabel yang ingin dihapus!");
            return;
        }

        int id = (int) model.getValueAt(row, 0);
        setBusy(true, "Deleting...");

        new Thread(() -> {
            try {
                Thread.sleep(600);
                dao.delete(id);
                List<Barang> list = dao.getAll();

                SwingUtilities.invokeLater(() -> {
                    updateTable(list);
                    tfNama.setText("");
                    tfHarga.setText("");
                    setBusy(false, "Deleted!");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Error");
                    JOptionPane.showMessageDialog(this, "Error hapus data: " + ex.getMessage());
                });
            }
        }).start();
    }

    private void searchBarang() {
        String keyword = tfCari.getText();
        boolean safe = chkSafeMode.isSelected();
        setBusy(true, "Searching...");

        new Thread(() -> {
            try {
                List<Barang> list = safe ? dao.searchSafe(keyword) : dao.searchVulnerable(keyword);
                SwingUtilities.invokeLater(() -> {
                    updateTable(list);
                    String mode = safe ? "PreparedStatement (Aman)" : "Statement (Rentan)";
                    setBusy(false, mode + " - " + list.size() + " hasil");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "SQL Error");
                    JOptionPane.showMessageDialog(this, "Error cari data: " + ex.getMessage());
                });
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BarangGUI().setVisible(true));
    }
}
