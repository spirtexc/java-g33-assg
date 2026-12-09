/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package g33_assg;

/**
 *
 * @author cwz
 */
public class G33_assg {
    public static void main(String[] args) {
        Restore.restore();          // reset data/ from src/data/ on every start (if dont need just remove this line 
        //Restore.restoreMissing(); // or: only copy files that are missing
        new login().setVisible(true);
    }
    
}
