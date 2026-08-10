package controller.GestionePersonale;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Enumeration;
import javax.swing.JFrame;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.AbstractButton;
import javax.swing.ImageIcon;
import view.HomepageDatore;
import view.HomepageAmministratore;
import view.ListaImpiegati;
import view.ModificaInfoImpiegato;
import view.AssumiImpiegatoBoundary;
import view.ProfiloPopup;
import model.DBMSBoundary;
import misc.MailSender;
import static org.passay.AllowedCharacterRule.ERROR_CODE;
import org.passay.CharacterData;
import org.passay.CharacterRule;
import org.passay.EnglishCharacterData;
import org.passay.PasswordGenerator;
import org.springframework.security.crypto.bcrypt.BCrypt;
import view.Errore;

public class AssumiLicenziaControl {

    HomepageDatore HPD;
    HomepageAmministratore HPA;
    ListaImpiegati LI;
    ModificaInfoImpiegato MII;
    AssumiImpiegatoBoundary AIB;
    ResultSet rs;

    public AssumiLicenziaControl() {
    }

    public void ModificaInfoImpiegatoButtonPressed(JFrame homepage) {
        if (homepage instanceof HomepageDatore) {
            this.HPD = (HomepageDatore) homepage;
        }
        if (homepage instanceof HomepageAmministratore) {
            this.HPA = (HomepageAmministratore) homepage;
        }
        ResultSet rs = DBMSBoundary.getQuery("select * from impiegato where matricola != '000000';");
        JFrame ListaImpiegati = new ListaImpiegati(this, rs, "ModificaImpiegato");
        if (HPD != null) {
            Enumeration<AbstractButton> buttons = HPD.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(false);
            }
        }
        if (HPA != null) {
            Enumeration<AbstractButton> buttons = HPA.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(false);
            }
        }
        ListaImpiegati.setVisible(true);
        ListaImpiegati.setAlwaysOnTop(true);
    }

    public void workerSelected(ListaImpiegati LI, String matricola) {
        rs = null;
        this.LI = LI;
        try {
            Connection con = DBMSBoundary.getConnection();
            String query = "SELECT * FROM impiegato WHERE matricola = ?";
            PreparedStatement pstmt = con.prepareStatement(query);
            pstmt.setString(1, matricola);
            rs = pstmt.executeQuery();
            // Intentionally leaving PreparedStatement and ResultSet open as the ResultSet is passed to the UI layer.
            // Connection is a static singleton and should not be closed.
        } catch (SQLException ex) {
            Logger.getLogger(AssumiLicenziaControl.class.getName()).log(Level.SEVERE, null, ex);
        }
        JFrame ModificaInfoImpiegato = new ModificaInfoImpiegato(this, rs);
        LI.getHomeButton().setEnabled(false);

    }

    public void DisposeWindow(JFrame finestra) {
        finestra.dispose();
        if (HPD != null) {
            Enumeration<AbstractButton> buttons = HPD.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(true);
            }
        }
        if (HPA != null) {
            Enumeration<AbstractButton> buttons = HPA.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(true);
            }
        }

    }

    public void assumiImpiegatoButtonPressed(JFrame homepage) {
        if (homepage instanceof HomepageDatore) {
            this.HPD = (HomepageDatore) homepage;
        }
        if (homepage instanceof HomepageAmministratore) {
            this.HPA = (HomepageAmministratore) homepage;
        }
        JFrame AssumiImpiegatoBoundary = new AssumiImpiegatoBoundary(this);
        if (HPD != null) {
            Enumeration<AbstractButton> buttons = HPD.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(false);
            }
        }
        if (HPA != null) {
            Enumeration<AbstractButton> buttons = HPA.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(false);
            }
        }

    }

    public void licenziaImpiegatoButtonPressed(JFrame homepage) {
        if (homepage instanceof HomepageDatore) {
            this.HPD = (HomepageDatore) homepage;
        }
        if (homepage instanceof HomepageAmministratore) {
            this.HPA = (HomepageAmministratore) homepage;
        }
        ResultSet rs = DBMSBoundary.getQuery("select * from impiegato where matricola != '000000';");
        JFrame ListaImpiegati = new ListaImpiegati(this, rs, "LicenziaImpiegato");
        if (HPD != null) {
            Enumeration<AbstractButton> buttons = HPD.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(false);
            }
        }
        if (HPA != null) {
            Enumeration<AbstractButton> buttons = HPA.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(false);
            }
        }

    }

    public void sendData(String name, String surname, String mail, String cf, ImageIcon foto, String numero, int livello, String path) {
        int number = 0;
        
        ResultSet r = DBMSBoundary.getQuery("select count(matricola) from impiegato;");
        try {
            if(r.next()){
                number = r.getInt(1);
            }else {
                number = 0;
            }
        } catch (SQLException ex) {
            Logger.getLogger(AssumiLicenziaControl.class.getName()).log(Level.SEVERE, null, ex);
        }

        String matricola = this.generateMatricola(livello, number);
        String plainPW = generatePlainPassword(12);
        String passw = hashPassword(plainPW);

        long PINtemporaneo = this.generatePin(); //deve essere di 6 cifre e randomico
        //entrambi i metodi diventano campi del fantoccio

        MailSender.sendMail("darioromano212@gmail.com", "Password e Pin impiegato "+name+" "+surname+"", "Password: " + plainPW + "      Pin: " + PINtemporaneo+ "      Matricola: "+matricola+"");
        try {
            Connection con = DBMSBoundary.getConnection();
            String query = "insert into impiegato values(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = con.prepareStatement(query)) {
                pstmt.setString(1, matricola);
                pstmt.setString(2, surname);
                pstmt.setLong(3, PINtemporaneo);
                pstmt.setString(4, passw);
                pstmt.setString(5, name);
                pstmt.setInt(6, livello);
                pstmt.setString(7, mail);
                pstmt.setString(8, numero);
                pstmt.setNull(9, java.sql.Types.BLOB); // Assuming propic is BLOB
                pstmt.setNull(10, java.sql.Types.BOOLEAN); // Assuming _104 is boolean
                pstmt.setInt(11, 1);
                pstmt.setString(12, cf);
                pstmt.executeUpdate();
            }
        } catch (SQLException ex) {
            Logger.getLogger(AssumiLicenziaControl.class.getName()).log(Level.SEVERE, null, ex);
        } // inserisci impiegato

        try {
            if(path!= null){
            DBMSBoundary.updatePropic(matricola, new FileInputStream(path));
            }
        } catch (FileNotFoundException ex) {
            Logger.getLogger(AssumiLicenziaControl.class.getName()).log(Level.SEVERE, null, ex);
        }

    }

    public void submitForm(String name, String surname, String mail, String cf, String numero, int livello, InputStream in, String matricola, boolean updatePropic) {

        try {
            Connection con = DBMSBoundary.getConnection();
            String query = "UPDATE Impiegato SET cognome = ?, nome = ?, livello = ?, email = ?, tel = ?, _104 = ? WHERE matricola = ?";
            try (PreparedStatement pstmt = con.prepareStatement(query)) {
                pstmt.setString(1, surname);
                pstmt.setString(2, name);
                pstmt.setInt(3, livello + 1);
                pstmt.setString(4, mail);
                pstmt.setString(5, numero);
                pstmt.setNull(6, java.sql.Types.BOOLEAN); // Assuming _104 is a boolean or similar
                pstmt.setString(7, matricola);
                pstmt.executeUpdate();
            }
        } catch (SQLException ex) {
            Logger.getLogger(AssumiLicenziaControl.class.getName()).log(Level.SEVERE, null, ex);
        }

        if (updatePropic) {
            DBMSBoundary.updatePropic(matricola, in);
        }

    }

    public void disposeWindow(JFrame finestra) {
        if (finestra instanceof ModificaInfoImpiegato) {
            if (LI != null) {
                LI.dispose();
            }
        }
        if (finestra instanceof ProfiloPopup) {
            if (LI != null) {
                LI.dispose();
            }
        }
        finestra.dispose();
        if (HPD != null) {
            Enumeration<AbstractButton> buttons = HPD.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(true);
            }
        }
        if (HPA != null) {
            Enumeration<AbstractButton> buttons = HPA.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(true);
            }
        }
    }

    public void disposeProfiloPopup(ProfiloPopup pp) {
        pp.dispose();
        for (int i = 0; i < LI.getImpiegati().size(); ++i) {
            LI.getImpiegati().get(i).getUseThisToHandleClick().setEnabled(true);
            LI.getSearchField().setEditable(true);
            LI.getHomeButton().setEnabled(true);
        }
    }

    public String generateMatricola(int livello, int numero_impiegati) {
        return String.valueOf(livello * 100000 + numero_impiegati);
    }

    public long generatePin() {
        SecureRandom r = new SecureRandom();
        long low = 100000;
        long high = 999999;
        long PINtemp = r.nextLong(high - low) + low;
        ResultSet controllo = DBMSBoundary.getQuery("select pin from impiegato where impiegato.pin =" + PINtemp + ";");
        try {
            if (controllo.next()) {
                generatePin();

            }
        } catch (SQLException ex) {
            Logger.getLogger(AssumiLicenziaControl.class
                    .getName()).log(Level.SEVERE, null, ex);
        }
        return PINtemp;
    }

    /**
     * *****DA UTILIZZARE PER GENERARE UNA PASSWORD CASUALE******
     */
    private String generatePlainPassword(int lenght) {
        PasswordGenerator gen = new PasswordGenerator();
        CharacterData lowerCaseChars = EnglishCharacterData.LowerCase;
        CharacterRule lowerCaseRule = new CharacterRule(lowerCaseChars);
        lowerCaseRule.setNumberOfCharacters(2);

        CharacterData upperCaseChars = EnglishCharacterData.UpperCase;
        CharacterRule upperCaseRule = new CharacterRule(upperCaseChars);
        upperCaseRule.setNumberOfCharacters(2);

        CharacterData digitChars = EnglishCharacterData.Digit;
        CharacterRule digitRule = new CharacterRule(digitChars);
        digitRule.setNumberOfCharacters(2);

        CharacterData specialChars;
        specialChars = new CharacterData() {
            @Override
            public String getErrorCode() {
                return ERROR_CODE;
            }

            @Override
            public String getCharacters() {
                return "!@#$%^&*()_+";
            }
        };
        CharacterRule splCharRule = new CharacterRule(specialChars);
        splCharRule.setNumberOfCharacters(2);

        return gen.generatePassword(lenght, splCharRule, lowerCaseRule,
                upperCaseRule, digitRule);
    }

    /**
     * *****DA UTILIZZARE PER GENERARE L'HASH DI UNA PASSWORD PER SALVARLA NEL
     * DATABASE******
     */
    private String hashPassword(String password) {
        String hash = BCrypt.hashpw(password, BCrypt.gensalt());
        return hash;
    }

    public static void main(String[] args) {
    }

    public void SelectWorker(ListaImpiegati LI, String matricola) {
        rs = null;
        this.LI = LI;
        try {
            Connection con = DBMSBoundary.getConnection();
            String query = "SELECT * FROM impiegato WHERE matricola = ?";
            PreparedStatement pstmt = con.prepareStatement(query);
            pstmt.setString(1, matricola);
            rs = pstmt.executeQuery();
            // Intentionally leaving PreparedStatement and ResultSet open as the ResultSet is passed to the UI layer.
            // Connection is a static singleton and should not be closed.
        } catch (SQLException ex) {
            Logger.getLogger(AssumiLicenziaControl.class.getName()).log(Level.SEVERE, null, ex);
        }
        JFrame ProfiloPopup = new ProfiloPopup(this, rs);
        LI.getHomeButton().setEnabled(false);
        LI.getSearchField().setEditable(false);
        LI.setAlwaysOnTop(false);
        for (int i = 0; i < LI.getImpiegati().size(); ++i) {
            LI.getImpiegati().get(i).getUseThisToHandleClick().setEnabled(false);
        }

    }

    public void decisionTaken(String matricola) { //ha l'impiegato fantoccio
        try {
            Connection con = DBMSBoundary.getConnection();
            String query = "DELETE FROM impiegato WHERE matricola = ?";
            try (PreparedStatement pstmt = con.prepareStatement(query)) {
                pstmt.setString(1, matricola);
                pstmt.executeUpdate();
            }
        } catch (SQLException ex) {
            Logger.getLogger(AssumiLicenziaControl.class.getName()).log(Level.SEVERE, null, ex);
        }       //licenzia l'impiegato
        this.disposeWindow(LI);
    }

    public void verifyMail(String mail, AssumiImpiegatoBoundary AIB) {
        if (!((mail.contains("@") && mail.contains(".it")) || mail.contains("@gmail.com"))) {
            MostraErrore("mail errata");
        }
    }

    public void verifyMail(String mail, ModificaInfoImpiegato MII) {
        if (!((mail.contains("@") && mail.contains(".it")) || mail.contains("@gmail.com"))) {
            MostraErrore("mail errata");

        }
    }

    public void MostraErrore(String messaggio) {
        if (LI!= null){
            LI.getHomeButton().setEnabled(false);
        }
        if(MII!= null){
            Enumeration<AbstractButton> buttons = MII.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(false);
            }
        }
        if(AIB!= null){
            Enumeration<AbstractButton> buttons = AIB.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(false);
            }
        }
        new Errore(messaggio, this);
    }

    public void SubmitError(JFrame finestra) {
        if (LI!= null){
            LI.getHomeButton().setEnabled(true);
        }
        if(MII!= null){
            Enumeration<AbstractButton> buttons = MII.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(true);
            }
        }
        if(AIB!= null){
            Enumeration<AbstractButton> buttons = AIB.getButtonGroup1().getElements();
            while (buttons.hasMoreElements()) {
                buttons.nextElement().setEnabled(true);
            }
        }
    }

}
