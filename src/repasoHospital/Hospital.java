package repasoHospital;

import java.awt.EventQueue;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;


import javax.swing.JButton;




class ConnectionSingleton {
	private static Connection con;

	public static Connection getConnection() throws SQLException {
		String url = "jdbc:mysql://192.168.1.212:3306/hospital";
		String user = "alumno";
		String password = "alumno";
		if (con == null || con.isClosed()) {
			con = DriverManager.getConnection(url, user, password);
		}
		return con;
	}
}



public class Hospital {

	private JFrame frame;
	private JTable table;
	private JTextField txtId;
	private JTextField txtNombre;
	private JTextField txtHierro;
	private JTextField txtGlucosa;
	private JLabel lblTotal, lblDiabeticos, lblSumaHierro;
	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					Hospital window = new Hospital();
					window.frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the application.
	 */
	public Hospital() {
		initialize();
	}

	/**
	 * Initialize the contents of the frame.
	 */
	
	private void actualizarEstadisticas() {
	    String sql = "SELECT " +
	                 "COUNT(*) AS total, " +
	                 "SUM(CASE WHEN glucosa > 125 THEN 1 ELSE 0 END) AS diabeticos, " +
	                 "SUM(hierro) AS suma_hierro " +
	                 "FROM paciente";
	    try {
	        Connection con = ConnectionSingleton.getConnection();
	        PreparedStatement ps = con.prepareStatement(sql);
	        ResultSet rs = ps.executeQuery();

	        if (rs.next()) {
	            lblTotal.setText("Total Pacientes: " + rs.getInt("total"));
	            lblDiabeticos.setText("Diabéticos (>125): " + rs.getInt("diabeticos"));
	            lblSumaHierro.setText("Suma Total Hierro: " + rs.getInt("suma_hierro"));
	        }
	        
	        rs.close();
	        ps.close();
	    } catch (SQLException e) {
	        System.err.println("Error en estadísticas: " + e.getMessage());
	    }
	}
	
	private void initialize() {
		frame = new JFrame();
		frame.setBounds(100, 100, 685, 393);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.getContentPane().setLayout(null);
		
		DefaultTableModel model = new DefaultTableModel();
		model.addColumn("id");
		model.addColumn("Nombre");
		model.addColumn("Glucosa");
		model.addColumn("Hierro");
		
		try {
			Connection con = ConnectionSingleton.getConnection();
			Statement stmt = con.createStatement();
			ResultSet rs = stmt.executeQuery("SELECT * FROM paciente");
			while (rs.next()) {
				Object[] row = new Object[4];
				row[0] = rs.getInt("idpaciente");
				row[1] = rs.getString("nombre");
				row[2] = rs.getString("glucosa");
				row[3] = rs.getString("hierro");
				model.addRow(row);
			}
			rs.close();
			stmt.close();
		} catch (SQLException ex) {
			ex.printStackTrace();
		}

		table = new JTable(model);
		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setBounds(35, 11, 246, 136);
		frame.getContentPane().add(scrollPane);
		
		

		table.addMouseListener(new MouseAdapter() {
		    public void mouseClicked(MouseEvent e) {
		        int fila = table.getSelectedRow();
		        txtId.setText(table.getValueAt(fila, 0).toString());
		        txtNombre.setText(table.getValueAt(fila, 1).toString());
		        txtGlucosa.setText(table.getValueAt(fila, 2).toString());
		        txtHierro.setText(table.getValueAt(fila, 3).toString());
		     
		    }
		});
		
		JLabel lblNewLabel = new JLabel("Id:");
		lblNewLabel.setBounds(22, 158, 46, 14);
		frame.getContentPane().add(lblNewLabel);
		
		txtId = new JTextField();
		txtId.setBounds(45, 155, 86, 20);
		frame.getContentPane().add(txtId);
		txtId.setColumns(10);
		
		JLabel lblNewLabel_1 = new JLabel("Nombre:");
		lblNewLabel_1.setBounds(22, 183, 54, 14);
		frame.getContentPane().add(lblNewLabel_1);
		
		txtNombre = new JTextField();
		txtNombre.setBounds(86, 180, 86, 20);
		frame.getContentPane().add(txtNombre);
		txtNombre.setColumns(10);
		
		JLabel lblNewLabel_2 = new JLabel("Hierro:");
		lblNewLabel_2.setBounds(22, 233, 54, 14);
		frame.getContentPane().add(lblNewLabel_2);
		
		txtHierro = new JTextField();
		txtHierro.setBounds(86, 230, 86, 20);
		frame.getContentPane().add(txtHierro);
		txtHierro.setColumns(10);
		
		JLabel lblNewLabel_3 = new JLabel("Glucosa:");
		lblNewLabel_3.setBounds(22, 208, 54, 14);
		frame.getContentPane().add(lblNewLabel_3);
		
		txtGlucosa = new JTextField();
		txtGlucosa.setBounds(86, 205, 86, 20);
		frame.getContentPane().add(txtGlucosa);
		txtGlucosa.setColumns(10);
		
		JButton btnMostrar = new JButton("Mostrar");
		btnMostrar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent arg0) {
				try {
					Connection con = ConnectionSingleton.getConnection();
					Statement stmt = con.createStatement();
					ResultSet rs = stmt.executeQuery("SELECT * FROM paciente");
					model.setRowCount(0);
					while (rs.next()) {
						Object[] row = new Object[4];
						row[0] = rs.getInt("idpaciente");
						row[1] = rs.getString("nombre");
						row[2] = rs.getString("glucosa");
						row[3] = rs.getString("hierro");
						model.addRow(row);
					}
					
					rs.close();
					stmt.close();
					actualizarEstadisticas();
				} catch (SQLException ex) {
					JOptionPane.showMessageDialog(null, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
				}
			}
		});
		btnMostrar.setBounds(10, 258, 89, 23);
		frame.getContentPane().add(btnMostrar);
		
		JButton btnGuardar = new JButton("Guardar");
		btnGuardar.addActionListener(new ActionListener() {
		    public void actionPerformed(ActionEvent e) {

		        try {

		        	// Ejemplo dentro del botón Añadir
		        	if (txtNombre.getText().isEmpty() || !txtNombre.getText().matches("[a-zA-Z ]+")) {
		        	    JOptionPane.showMessageDialog(null, "Nombre inválido");
		        	    return;
		        	}

		        	if (!txtGlucosa.getText().matches("\\d{1,3}") || !txtHierro.getText().matches("\\d{1,3}")) {
		        	    JOptionPane.showMessageDialog(null, "Glucosa y Hierro deben ser números de 1 a 3 cifras");
		        	    return;
		        	}

		            // 2. CONEXIÓN Y SQL
		            Connection con = ConnectionSingleton.getConnection();

		            PreparedStatement ins_pstmt = con.prepareStatement( "INSERT INTO paciente (nombre, glucosa, hierro) VALUES (?,?,?)",
		                Statement.RETURN_GENERATED_KEYS
		            );

		            ins_pstmt.setString(1, txtNombre.getText());
		            ins_pstmt.setInt(2, Integer.parseInt(txtGlucosa.getText()));
		            ins_pstmt.setInt(3, Integer.parseInt(txtHierro.getText()));

		            
		            ins_pstmt.executeUpdate();

		           
		            ins_pstmt.close();

		           
		            // 5. UI
		            btnMostrar.doClick();
		            actualizarEstadisticas(); // Esto recarga los números
		            JOptionPane.showMessageDialog(null, "Videojuego añadido");

		        } catch (SQLException ex) {
		            JOptionPane.showMessageDialog(null, "Error SQL: " + ex.getMessage());
		        }
		    }
		});
		btnGuardar.setBounds(109, 258, 89, 23);
		frame.getContentPane().add(btnGuardar);
		
		JButton btnActualizar = new JButton("Actualizar");
		btnActualizar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				try {
					if (txtNombre.getText().isEmpty()) {
						JOptionPane.showMessageDialog(null, "El nombre no puede estar vacío", "Error", JOptionPane.ERROR_MESSAGE);
					
					
					} else {
						Connection con = ConnectionSingleton.getConnection();
						PreparedStatement upd_pstmt = con.prepareStatement("UPDATE paciente SET nombre = ?, glucosa = ?, hierro = ? WHERE idpaciente = ?");
						upd_pstmt.setString(1, txtNombre.getText());
						upd_pstmt.setInt(2, Integer.parseInt(txtGlucosa.getText()));
						upd_pstmt.setInt(3, Integer.parseInt(txtHierro.getText()));
						
						upd_pstmt.setInt(4, Integer.parseInt(txtId.getText()));
						upd_pstmt.executeUpdate();
						upd_pstmt.close();
						
						
						btnMostrar.doClick();
						actualizarEstadisticas(); // Esto recarga los números
					}
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(null, "Error al actualizar: verifique los datos", "Error", JOptionPane.ERROR_MESSAGE);
				}
			}
		});
		btnActualizar.setBounds(10, 292, 89, 23);
		frame.getContentPane().add(btnActualizar);
		
		JButton btnBorrar = new JButton("Borrar");
		btnBorrar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				try {
					Connection con = ConnectionSingleton.getConnection();
					PreparedStatement dele_pstmt = con.prepareStatement("DELETE FROM paciente WHERE idpaciente = ?");
					dele_pstmt.setInt(1, Integer.parseInt(txtId.getText()));
					dele_pstmt.executeUpdate();
					dele_pstmt.close();
					
					btnMostrar.doClick();
					actualizarEstadisticas(); // Esto recarga los números
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(null, "Selecciona un paciente válido", "Error", JOptionPane.ERROR_MESSAGE);
				}
			}
		});
		btnBorrar.setBounds(109, 292, 89, 23);
		frame.getContentPane().add(btnBorrar);
		
		lblTotal = new JLabel("Total pacientes: 0");
		lblTotal.setBounds(257, 183, 130, 14);
		frame.getContentPane().add(lblTotal);
		
		lblDiabeticos = new JLabel("Diabéticos (>125): 0");
		lblDiabeticos.setBounds(257, 221, 143, 14);
		frame.getContentPane().add(lblDiabeticos);
		
		lblSumaHierro = new JLabel("Suma Total Hierro: 0");
		lblSumaHierro.setBounds(258, 262, 129, 14);
		frame.getContentPane().add(lblSumaHierro);
	}
}
