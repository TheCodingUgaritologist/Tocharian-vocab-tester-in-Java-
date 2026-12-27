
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
        
        
        
        System.out.println ("Vill du lägga till ett ord (J/N)?");
        svar = imp.nextLine();
        if (svar.equalsIgnoreCase ("J"))
        {
            laesFler = true;
        }
        else
        {
            laesFler = false;
        }
        
        if (!laesFler)
        {
            System.out.println ("Vill du göra en repetitionsomgång?");
            svar = imp.nextLine ();
            if (svar.equalsIgnoreCase("J"))
            {
                System.out.println ("Skriv filens namn!");
                svar = imp.nextLine();
                testaGlosorMedFil (svar);
                return;
            }
        }
     
        
        while (laesFler && cntr < glosLista.length)
        {
            System.out.println ("Rot?");
            rt = imp.nextLine ();
            System.out.println ("Grundbetydelse?");
            bt1 = imp.nextLine ();
            System.out.println ("Presensform 3sg?");
            prs = imp.nextLine ();
            System.out.println ("Preteritumform?");
            prt = imp.nextLine ();
            System.out.println ("Ytterligare betydelse?");
            bt2 = imp.nextLine ();
            
            glosLista [cntr] = new TochariskaGlosa (rt, bt1, prs, bt2, prt);
            
            cntr++;
         
            
            System.out.println ("Vill du lägga till ett ord (J/N)?");
            svar = imp.nextLine();
            if (svar.equalsIgnoreCase ("J"))
            {
                laesFler = true;
            }
            else
            {
                laesFler = false;
            }
            
        }   
        
        System.out.println ("Vill du spara glosorna i en fil (J/N)?");
        
        if (imp.nextLine ().equalsIgnoreCase ("J"))
        {
            int j=0;
            String sparFilsNamn;
            
            System.out.println ("Vad skall filen heta?");
            sparFilsNamn = imp.nextLine ();
            SparFil filen = new SparFil (sparFilsNamn);
            while (j < cntr)
            {
                filen.sparaGlosa (glosLista [j]);
                j++;               
            }
            
            filen.close();
            System.out.println ("Filen sparad!" + "\n");
            System.out.println ("Vill du göra en repetitionsomgång?");
            svar = imp.nextLine ();
            if (svar.equalsIgnoreCase("J"))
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
            throw new IOException("Verkar var fel sorts fil; posterna är inte delbara med 5!");
        }
        
        TochariskaGlosa [] laestaGlosListan = IntStream.range(0, testOrden.length / 5).mapToObj(i -> new TochariskaGlosa 
        (testOrden [i * 5],
        testOrden [i * 5 + 1],
        testOrden [i * 5 + 2],
        testOrden [i * 5 + 3],
        testOrden [i * 5 + 4]))
        .toArray(TochariskaGlosa []::new);
        
        System.out.println ("Vill du blanda högen innan testet (J/N)?");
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
        
       System.out.println ("Vill du blanda högen innan testet (J/N)?");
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
            System.out.println("Vad betyder roten " + rot);
             
            if (impa.nextLine().equalsIgnoreCase(betydelse1))
            {
                System.out.println ("Rätt!");
                if (!betydelse2.isEmpty() && !betydelse2.equals ("0"))
                {
                    System.out.println ("Kan du den andra betydelsen?");
                    if (impa.nextLine().equalsIgnoreCase (betydelse2))
                    {
                        System.out.println ("Utmärkt!");
                    }
                    else
                    {
                        System.out.println ("Nix, den andra betydelsen är " + betydelse2 + "!");
                    }
                }
                System.out.println ("Vet du presensformen, när vi nu talar om det?");
                if (impa.nextLine ().equalsIgnoreCase (presens))
                {
                    System.out.println ("Rätt!");
                }
                else
                {
                    System.out.println ("Tyvärr inte; presensformen av roten " + rot + " är " + presens + ".");
                }
                System.out.println ("Och preteritumformen? Den kan du kanske?");
                if (impa.nextLine ().equalsIgnoreCase (preteritum))
                {
                    System.out.println ("Yey! Det stämmer!");
                }
                else
                {
                    System.out.println ("Nej, fel. Roten " + rot + " har " + preteritum + " som preteritumform.");
                }
            }
            else
            {
                System.out.println ("Nope! Roten betyder " + betydelse1 + ".");
                  
            }
           
              
        }
        
        if (trngsSlag == 1)
        {
            System.out.println ("Roten " + rot + " har presensformen " + presens + ". Kan du preteritumformen?");
            if (impa.nextLine().equalsIgnoreCase (preteritum))
            {
                System.out.println ("Yes! Snyggt");
            }
            else
            {
                System.out.println ("Tyvärr; preteritumformen är " + preteritum + "!");
            }
        }
        
        if (trngsSlag == 2)
        {
            System.out.println ("Vilken rot betyder " + betydelse1 + "?");
            
            if (impa.nextLine().equalsIgnoreCase(rot))
            {
                System.out.println ("Rätt!");
                System.out.println ("Vet du vad den heter i presens?");
                if (impa.nextLine().equalsIgnoreCase(presens))
                {
                    System.out.println ("Mycket bra!");
                }
                else
                {
                    System.out.println ("Mnjä, presensformen heter " + presens + ".");
                }
                System.out.println ("Vet du vad den heter i preteritum?");
                if (impa.nextLine().equalsIgnoreCase (preteritum))
                {
                    System.out.println ("Yes! Rätt på preteritum! Vackert!");
                }
                else
                {
                    System.out.println ("Tyvärr; preteritumformen är " + preteritum + ".");
                }
            }
            else
            {
                System.out.println ("Nope! Den roten heter " + rot + ".");
            }
        }
        
        if (trngsSlag == 3)
        {
            System.out.println ("Om jag säger roten " + rot + " som betyder " + betydelse1 + ", kan du då säga presensformen?");
            if (impa.nextLine ().equalsIgnoreCase (presens))
            {
                System.out.println ("Yes! Helt riktigt!");
            }
            else
            {
                System.out.println ("Tyvärr stämmer det inte; presensformen för roten " + rot + " råkar tyvärr vara " + presens + ".");
            }
        }
            
      }
}
