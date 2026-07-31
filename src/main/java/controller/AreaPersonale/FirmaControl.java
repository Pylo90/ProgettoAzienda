package controller.AreaPersonale;

import controller.GestioneCalendario.AperturaChiusuraControl;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.Enumeration;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.AbstractButton;
import javax.swing.JFrame;
import model.DBMSBoundary;
import view.Errore;
import view.FirmaForm;
import view.HomepageAmministratore;
import view.HomepageImpiegato;
import view.Notifica;
import view.RitardoBoundary;

public class FirmaControl {

    HomepageImpiegato HPI;
    HomepageAmministratore HPA;
    FirmaForm FF;
    RitardoBoundary RB;
    String funzione;

    public FirmaControl() {

    }

    public void firmaINButtonPressed() {
        //firma in ingresso
        funzione = "in";
        JFrame firmaForm = new FirmaForm(this, funzione);

    }

    public void firmaOUTButtonPressed() {
        //firma in uscita
        funzione = "out";
        JFrame firmaForm = new FirmaForm(this, funzione);

    }

    public void firmaRitardoButtonPressed(JFrame HP) {
        if (HP instanceof HomepageImpiegato) {
            this.HPI = (HomepageImpiegato) HP;
            Enumeration<AbstractButton> buttons = HPI.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(false);
            }
        }
        if (HP instanceof HomepageAmministratore) {
            this.HPA = (HomepageAmministratore) HP;
            Enumeration<AbstractButton> buttons = HPA.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(false);
            }
        }

        JFrame RitardoBoundary = new RitardoBoundary(this);

    }

    public void DisposeWindow(JFrame finestra) {
        finestra.dispose();
        if (HPI != null) {
            Enumeration<AbstractButton> buttons = HPI.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(true);
            }
        }
    }

    public void MostraErrore(String messaggio) {
        if (FF != null) {
            Enumeration<AbstractButton> buttons = FF.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(false);
            }
        }
        if (RB != null) {
            Enumeration<AbstractButton> buttons = RB.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(false);
            }
        }
        new Errore(messaggio, this);
    }

    public void MostraNotifica(String messaggio) {
        if (FF != null) {
            Enumeration<AbstractButton> buttons = FF.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(false);
            }
        }
        if (RB != null) {
            Enumeration<AbstractButton> buttons = RB.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(false);
            }
        }
        new Notifica(messaggio, this);
    }

    public void SubmitError(JFrame finestra) {
        finestra.dispose();
        if (FF != null) {
            Enumeration<AbstractButton> buttons = FF.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(true);
            }
        }
        if (RB != null) {
            Enumeration<AbstractButton> buttons = RB.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(true);
            }
        }
    }

    public void SubmitNotice(JFrame finestra) {
        finestra.dispose();
        if (FF != null) {
            Enumeration<AbstractButton> buttons = FF.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(true);
            }
        }
        if (RB != null) {
            Enumeration<AbstractButton> buttons = RB.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(true);
            }
        }
    }

    public void submitBadgeIn(String nome, String cognome, String matricola) {
        //firma in entrata
        if (LocalTime.now().getMinute() <= 10) {
            try {
                // SECURITY FIX: Parameterized query to prevent SQL injection.
                // DBMSBoundary.getConnection() returns a static connection, do NOT close it (no try-with-resources for conn)
                Connection conn = DBMSBoundary.getConnection();
                String sql = "SELECT T.livello FROM impiegato I, assegnazione_turno AT, turno T WHERE I.servizio_firmato is null AND I.matricola=? && I.nome =? && I.cognome=? && I.matricola = AT.impiegato && T.id = AT.turno AND T.data_ = ? AND T.ora = ? ORDER BY T.ora ASC;";

                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, matricola);
                    pstmt.setString(2, nome);
                    pstmt.setString(3, cognome);
                    pstmt.setString(4, LocalDate.now().toString());
                    pstmt.setInt(5, LocalTime.now().getHour());

                    try (ResultSet rs = pstmt.executeQuery()) {
                        if (rs.next()) {
                            String updateSql = "UPDATE impiegato SET servizio_firmato = ? WHERE matricola = ?";
                            try (PreparedStatement pstmtUp = conn.prepareStatement(updateSql)) {
                                pstmtUp.setInt(1, rs.getInt(1));
                                pstmtUp.setString(2, matricola);
                                pstmtUp.executeUpdate();
                            }
                            AperturaChiusuraControl.checkEmployees();
                            MostraNotifica("Entrata firmato correttamente");
                        } else {
                            MostraErrore("Non è prevista la presenza dell'impiegato in questo orario o credenziali errate");
                        }
                    }
                }
            } catch (SQLException ex) {
                Logger.getLogger(FirmaControl.class.getName()).log(Level.SEVERE, null, ex);
            }

        } else {
            MostraErrore("Sono passati i primi 10 minuti dall'inizio del turno, firma in ritardo");
        }
    }

    public void submitBadgeOut(String nome, String cognome, String matricola) {
        //firma in uscita
        try {
            // SECURITY FIX: Parameterized query to prevent SQL injection.
            // DBMSBoundary.getConnection() returns a static connection, do NOT close it (no try-with-resources for conn)
            Connection conn = DBMSBoundary.getConnection();
            String sql = "SELECT T.livello FROM impiegato I, assegnazione_turno AT, turno T WHERE I.servizio_firmato is not null AND I.matricola=? && I.nome =? && I.cognome=? && I.matricola = AT.impiegato && T.id = AT.turno AND T.data_ = ? AND T.ora = ? ORDER BY T.ora ASC;";

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, matricola);
                pstmt.setString(2, nome);
                pstmt.setString(3, cognome);
                pstmt.setString(4, LocalDate.now().toString());
                pstmt.setInt(5, LocalTime.now().getHour());

                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        String updateSql = "UPDATE impiegato SET servizio_firmato = ? WHERE matricola = ?";
                        try (PreparedStatement pstmtUp = conn.prepareStatement(updateSql)) {
                            pstmtUp.setInt(1, rs.getInt(1));
                            pstmtUp.setString(2, matricola);
                            pstmtUp.executeUpdate();
                        }
                        AperturaChiusuraControl.checkEmployees();
                        MostraNotifica("Uscita firmato correttamente");
                    } else {
                        MostraErrore("Non è stata trovata una firma in entrata, impossibile firmare l'uscita");
                    }
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(FirmaControl.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void submitForm(String nome, String cognome, String matricola, String motivazione) {
        //firma in ritardo
        try {
            // SECURITY FIX: Parameterized query to prevent SQL injection.
            // DBMSBoundary.getConnection() returns a static connection, do NOT close it (no try-with-resources for conn)
            Connection conn = DBMSBoundary.getConnection();
            String sql = "SELECT T.ora, I.livello FROM impiegato I, assegnazione_turno AT, turno T WHERE I.servizio_firmato is null AND I.matricola=? && I.nome =? && I.cognome=? && I.matricola = AT.impiegato && T.id = AT.turno;";

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, matricola);
                pstmt.setString(2, nome);
                pstmt.setString(3, cognome);

                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        String insertSql = "INSERT INTO ritardo VALUES (?, ?, ?, ?)";
                        try (PreparedStatement pstmtInsert = conn.prepareStatement(insertSql)) {
                            pstmtInsert.setString(1, matricola);

                            String dateStr = String.valueOf(Calendar.getInstance().get(Calendar.YEAR))
                                    + "-" + String.format("%02d", Calendar.getInstance().get(Calendar.MONTH) + 1)
                                    + "-" + String.format("%02d", Calendar.getInstance().get(Calendar.DAY_OF_MONTH));
                            pstmtInsert.setString(2, dateStr);

                            pstmtInsert.setString(3, rs.getString("ora"));
                            pstmtInsert.setString(4, motivazione);
                            pstmtInsert.executeUpdate();
                        }

                        String updateSql = "UPDATE impiegato SET servizio_firmato = ?";
                        try (PreparedStatement pstmtUpdate = conn.prepareStatement(updateSql)) {
                            pstmtUpdate.setInt(1, rs.getInt("livello"));
                            pstmtUpdate.executeUpdate();
                        }

                        AperturaChiusuraControl.checkEmployees();
                        MostraNotifica("Ritardo firmato correttamente");

                    } else {
                        MostraErrore("Credenziali errate");
                    }
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(FirmaControl.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

}
