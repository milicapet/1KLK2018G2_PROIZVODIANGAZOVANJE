/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package baza;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.Predaje;
import model.Predmet;
import model.Profesor;
import model.Status;
import model.Zvanje;

/**
 *
 * @author milic
 */
public class DBBroker {

    public List<Profesor> vratiListuProfesoraIzBaze() {
        String upit = "SELECT * FROM profesor";
        List<Profesor> lista = new ArrayList<>();
        try {
            Statement st = Konekcija.getInstance().getConnection().createStatement();
            ResultSet rs = st.executeQuery(upit);
            while (rs.next()) {
                int id = rs.getInt("id");
                String ime = rs.getString("ime");
                String prezime = rs.getString("prezime");
                Zvanje zvanje = Zvanje.valueOf(rs.getString("zvanje"));
                Status status = Status.valueOf(rs.getString("status"));

                Profesor p = new Profesor(id, ime, prezime, status, zvanje);
                lista.add(p);
            }
        } catch (SQLException ex) {
            Logger.getLogger(DBBroker.class.getName()).log(Level.SEVERE, null, ex);
        }
        return lista;
    }

    public void izmeniProfesora(int id, String ime, String prezime, Zvanje z) {
        String upit = "UPDATE profesor SET ime = ?, prezime = ?, zvanje = ? WHERE id = ?;";
        try {
            PreparedStatement ps = Konekcija.getInstance().getConnection().prepareStatement(upit);
            ps.setString(1, ime);
            ps.setString(2, prezime);
            ps.setString(3, String.valueOf(z));
            ps.setInt(4, id);
            ps.executeUpdate();
            Konekcija.getInstance().getConnection().commit();
        } catch (SQLException ex) {
            Logger.getLogger(DBBroker.class.getName()).log(Level.SEVERE, null, ex);
        }

    }

    public List<Predaje> vratiListuAngazovanjaIzBaze(List<Profesor> selektovaniProfesori) {
        List<Predaje> lista = new ArrayList<>();
        for (Profesor p : selektovaniProfesori) {
            String upit = "SELECT * FROM predaje\n"
                    + "JOIN profesor ON predaje.profesor = profesor.id\n"
                    + "JOIN predmet ON predaje.predmet = predmet.id\n"
                    + "WHERE predaje.profesor = " + p.getId();
            System.out.println(upit);
            try {
                Statement st = Konekcija.getInstance().getConnection().createStatement();
                ResultSet rs = st.executeQuery(upit);
                while (rs.next()) {
                    int idPredmeta = rs.getInt("predaje.predmet");
                    String nazivPredmeta = rs.getString("predmet.naziv");
                    int ESPB = rs.getInt("predmet.ESPB");
                    
                    Predmet predmet = new Predmet(idPredmeta, nazivPredmeta, ESPB);
                    int idANg = rs.getInt("predaje.id");
                    Predaje predaje = new Predaje(idANg, p, predmet);
                    lista.add(predaje);                                       
                }
            } catch (SQLException ex) {
                Logger.getLogger(DBBroker.class.getName()).log(Level.SEVERE, null, ex);
            }

        }
        for (Predaje pr : lista) {
            System.out.println(pr);
        }
        return lista;
    }

}
