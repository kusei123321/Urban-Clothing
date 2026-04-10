
package config;

public class UserSession {
    
    public static int id;
    public static String fname;
    public static String lname;
    public static String email;
    public static String username;
    public static String role;
    public static boolean isLoggedIn = false;

    public static void clear() {
        id = 0;
        fname = null;
        lname = null;
        email = null;
        username = null;
        role = null;
        isLoggedIn = false;
    }

    public static void setUser(int id, String fname, String lname, String string, String em, String status, String type, String username) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
}
