/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package g33_assg;
import static g33_assg.Utility.load;
import java.io.IOException;
import java.util.List;
import java.util.Scanner; 

/**
 *
 * @author cwz
 */
public class ManagerOld {
    public void testSelect()throws IOException{
        System.out.println();
        Utility u = new Utility();
        List<Utility.Users> Users = load();
        u.printAllUsers("Loaded Users", Users);
            
        
        
        
        Scanner s = new Scanner(System.in);
        System.out.print("select : ");
        String select = s.nextLine();
        if (select.equals("0")){
            test();
        }else if (select.equals("1")){
            test1();
        }else if (select.equals("2")){
            test2();
        }else {}
        
    }
    public void test(){
        System.out.print("0");
    } public void test1(){
        System.out.print("1");
    } public void test2(){
        System.out.print("2");
    }
}
