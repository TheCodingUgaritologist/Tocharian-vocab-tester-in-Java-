// English version; remove (eng) from file name if you want to compile this!


package tochariskatest;
import java.util.Scanner;
import java.util.concurrent.ThreadLocalRandom;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.IntStream;
import java.util.Collections;



public class TochariskaTest 
{

    public static void main(String[] args) throws IOException 
    {
        Scanner imp;
        imp = new Scanner (System.in);
        
        String svar;
        String rt;
        String bt1;
        String bt2;
        String prs;
        String prt;
        TochariskaGlosa [] glosLista = new TochariskaGlosa [100];
        int cntr = 0;
        boolean laesFler = false;
        
        
        
        System.out.println ("Do you want to add a word (Y/N)?");
        svar = imp.nextLine();
        if (svar.equalsIgnoreCase ("Y"))
        {
            laesFler = true;
        }
        else
        {
            laesFler = false;
        }
        
        if (!laesFler)
        {
            System.out.println ("Wanna do a review round? (Y/N)");
            svar = imp.nextLine ();
            if (svar.equalsIgnoreCase("Y"))
            {
                System.out.println ("Type the name of the file containing the vocab!");
                svar = imp.nextLine();
                testaGlosorMedFil (svar);
                return;
            }
        }
     
        
        while (laesFler && cntr < glosLista.length)
        {
            System.out.println ("Root?");
            rt = imp.nextLine ();
            System.out.println ("Meaning?");
            bt1 = imp.nextLine ();
            System.out.println ("Present 3sg?");
            prs = imp.nextLine ();
            System.out.println ("Preterite?");
            prt = imp.nextLine ();
            System.out.println ("Additional meaning?");
            bt2 = imp.nextLine ();
            
            glosLista [cntr] = new TochariskaGlosa (rt, bt1, prs, bt2, prt);
            
            cntr++;
         
            
            System.out.println ("Do you wish to add a word (Y/N)?");
            svar = imp.nextLine();
            if (svar.equalsIgnoreCase ("Y"))
            {
                laesFler = true;
            }
            else
            {
                laesFler = false;
            }
            
        }   
        
        System.out.println ("Would you like to save the vocab items to a file (Y/N)?");
        
        if (imp.nextLine ().equalsIgnoreCase ("Y"))
        {
            int j=0;
            String sparFilsNamn;
            
            System.out.println ("What should the file be called?");
            sparFilsNamn = imp.nextLine ();
            SparFil filen = new SparFil (sparFilsNamn);
            while (j < cntr)
            {
                filen.sparaGlosa (glosLista [j]);
                j++;               
            }
            
            filen.close();
            System.out.println ("File saved!" + "\n");
            System.out.println ("Wanna do a review round? (Y/N)");
            svar = imp.nextLine ();
            if (svar.equalsIgnoreCase("Y"))
            {
                testaGlosorMedFil (sparFilsNamn);
            }
        }
        else
        {
            testaGlosorUtanFil (Arrays.copyOf(glosLista, cntr));
            return;
        }
        
  
    }

    public static void testaGlosorMedFil (String filnamnet) throws IOException
    {
        String [] testOrden;
        Scanner impc = new Scanner (System.in);
        
        try (var laestaRader = Files.lines(Path.of(filnamnet)))
        {
            testOrden = laestaRader.flatMap(rad -> Arrays.stream(rad.split("\t"))).map(String::strip).filter(s -> !s.isEmpty()).toArray(String[]::new);  
        }
        
        if (testOrden.length % 5 != 0) 
        {
            throw new IOException("This seems like the wrong type of file; the entries cannot be divided by 5!");
        }
        
        TochariskaGlosa [] laestaGlosListan = IntStream.range(0, testOrden.length / 5).mapToObj(i -> new TochariskaGlosa 
        (testOrden [i * 5],
        testOrden [i * 5 + 1],
        testOrden [i * 5 + 2],
        testOrden [i * 5 + 3],
        testOrden [i * 5 + 4]))
        .toArray(TochariskaGlosa []::new);
        
        System.out.println ("Do you wish to shuffle the deck before testing (Y/N)?");
       if (impc.nextLine().equalsIgnoreCase ("N"))
       {
           Arrays.stream (laestaGlosListan).forEach(item -> item.testa());
       }        
       else
       {
           TochariskaGlosa[] scrambladLaestLista = Arrays.copyOf(laestaGlosListan, laestaGlosListan.length);
           Collections.shuffle(Arrays.asList(scrambladLaestLista));
           Arrays.stream (scrambladLaestLista).forEach(item -> item.testa());
       }
        
        
        
        
    }  
    
    
    public static void testaGlosorUtanFil (TochariskaGlosa [] listan) throws IOException
    {
       Scanner impb = new Scanner (System.in);
        
       System.out.println ("Do you wish to shuffle the deck before testing (Y/N)?");
       if (impb.nextLine().equalsIgnoreCase ("N"))
       {
           Arrays.stream (listan).forEach(item -> item.testa());
       }        
       else
       {
           TochariskaGlosa[] scrambladLista = Arrays.copyOf(listan, listan.length);
           Collections.shuffle(Arrays.asList(scrambladLista));
           Arrays.stream (scrambladLista).forEach(item -> item.testa());
       }
        
        
        
    }  
    
}


class SparFil extends FileWriter
{

    public SparFil (String n) throws IOException
    {
        super (n,true);
    }
    
    public void sparaGlosa (TochariskaGlosa glosan) throws IOException
    {
        write (glosan.rot);
        write ("\t");
        
        write (glosan.betydelse1);
        write ("\t");
        
        write (glosan.presens);
        write ("\t");
        
        if (glosan.betydelse2.equals (""))
        {
            write ("0");
            write ("\t");  
        }
        else
        {
            write (glosan.betydelse2);
            write ("\t"); 
        }
        
        if (glosan.preteritum.equals (""))
        {
            write ("0");
            write ("\t");  
        }
        else
        {
            write (glosan.preteritum);
            write ("\t"); 
        }
        
        write ("\n");
    }
}



class TochariskaGlosa
{
    String rot;
    String presens;
    String preteritum;
    String betydelse1;
    String betydelse2;
    
    public TochariskaGlosa (String r, String bet, String pres, String bet2, String pret)
    {
        rot=r;
        betydelse1=bet;
        presens=pres;
        preteritum=pret;
        betydelse2=bet2;       
    }
    
    public void testa ()
    {
          
        int trngsSlag = ThreadLocalRandom.current().nextInt(4);
        Scanner impa = new Scanner (System.in);
          
        if (trngsSlag == 0)
        {
            System.out.println("What is the meaning of the root " + rot);
             
            if (impa.nextLine().equalsIgnoreCase(betydelse1))
            {
                System.out.println ("Correct!");
                if (!betydelse2.isEmpty() && !betydelse2.equals ("0"))
                {
                    System.out.println ("Do you know the second meaning of said root?");
                    if (impa.nextLine().equalsIgnoreCase (betydelse2))
                    {
                        System.out.println ("Excellent!");
                    }
                    else
                    {
                        System.out.println ("Nope, the second meaning is " + betydelse2 + "!");
                    }
                }
                System.out.println ("Speaking of... Do you know the present tense form?");
                if (impa.nextLine ().equalsIgnoreCase (presens))
                {
                    System.out.println ("Correct!");
                }
                else
                {
                    System.out.println ("Sadly, that's wrong; the present tense of root " + rot + " is " + presens + ".");
                }
                System.out.println ("And the preterite? Maybe you know that one?");
                if (impa.nextLine ().equalsIgnoreCase (preteritum))
                {
                    System.out.println ("Yey! Exactly!");
                }
                else
                {
                    System.out.println ("Nope, wrong, I'm afraid. The root " + rot + " has " + preteritum + " as its preterite.");
                }
            }
            else
            {
                System.out.println ("'Fraid not! The root means " + betydelse1 + ".");
                  
            }
           
              
        }
        
        if (trngsSlag == 1)
        {
            System.out.println ("The root " + rot + " has the present tense form " + presens + ". Do you know its preterite?");
            if (impa.nextLine().equalsIgnoreCase (preteritum))
            {
                System.out.println ("Yes! Nice");
            }
            else
            {
                System.out.println ("Sorry; the preterite is " + preteritum + "!");
            }
        }
        
        if (trngsSlag == 2)
        {
            System.out.println ("What root means " + betydelse1 + "?");
            
            if (impa.nextLine().equalsIgnoreCase(rot))
            {
                System.out.println ("Correct!");
                System.out.println ("Do you know its corresponding present?");
                if (impa.nextLine().equalsIgnoreCase(presens))
                {
                    System.out.println ("Very good!");
                }
                else
                {
                    System.out.println ("Not really; the present tense form is " + presens + ".");
                }
                System.out.println ("Do you know what it is in the preterite?");
                if (impa.nextLine().equalsIgnoreCase (preteritum))
                {
                    System.out.println ("Yes! Correct on the preterite!");
                }
                else
                {
                    System.out.println ("Sorry, but no; the preterite is " + preteritum + ".");
                }
            }
            else
            {
                System.out.println ("Nope! That root is " + rot + ".");
            }
        }
        
        if (trngsSlag == 3)
        {
            System.out.println ("If I give you the root " + rot + ", which translates to " + betydelse1 + ", can you tell me its present?");
            if (impa.nextLine ().equalsIgnoreCase (presens))
            {
                System.out.println ("Yes! Perfect!");
            }
            else
            {
                System.out.println ("That's a negatory; the present of root " + rot + " happens to be " + presens + ".");
            }
        }
            
      }
}
