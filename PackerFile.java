import java.io.*;
import java.util.*;

class Packer
{
    private String folderName;
    private String packName;
    private final byte key = 0x11;

    public Packer(String folderName, String packName)
    {
        this.folderName = folderName;
        this.packName = packName;
    }

    public void packFiles()
    {
        File folder = new File(folderName);

        if(folder.exists() && folder.isDirectory())
        {
            FileOutputStream fos = null;

            try
            {
                File packFile = new File(packName);
                packFile.createNewFile();
                fos = new FileOutputStream(packFile);

                File[] fileList = folder.listFiles();

                System.out.println("Folder is created");
                System.out.println("Number of files: " + fileList.length);

                for(File file : fileList)
                {
                    if(file.getName().endsWith(".txt"))
                    {
                        packSingleFile(file, fos);
                    }
                }
            }
            catch(FileNotFoundException eobj)
            {
                System.out.println("Packed file cannot be created or opened.");
            }
            catch(IOException eeobj)
            {
                System.out.println("I/O error occurred while packing files.");
            }
            finally
            {
                try
                {
                    if(fos != null)
                        fos.close();
                }
                catch(IOException eobj)
                {
                    System.out.println("Error while closing packed file.");
                }
            }
        }
        else
        {
            System.out.println("There is no such folder.");
        }
    }

    private void packSingleFile(File file, FileOutputStream fos)
    {
        FileInputStream fis = null;

        try
        {
            fis = new FileInputStream(file);

            byte[] buffer = new byte[1024];

            // Header formation
            String header = file.getName() + " " + file.length();

            while(header.length() < 100)
            {
                header += " ";
            }

            byte[] headerBytes = header.getBytes();

            // Write header
            fos.write(headerBytes, 0, 100);

            int bytesRead;

            while((bytesRead = fis.read(buffer)) != -1)
            {
                // Encryption logic
                for(int i = 0; i < bytesRead; i++)
                {
                    buffer[i] = (byte)(buffer[i] ^ key);
                }

                fos.write(buffer, 0, bytesRead);
            }
        }
        catch(FileNotFoundException eobj)
        {
            System.out.println("Input file not found: " + file.getName());
        }
        catch(IOException eeobj)
        {
            System.out.println("Error while reading/writing file: " + file.getName());
        }
        finally
        {
            try
            {
                if(fis != null)
                    fis.close();
            }
            catch(IOException e)
            {
                System.out.println("Error while closing input file.");
            }
        }
    }
}

class PackerFile
{
    public static void main(String[] args)
    {
        Scanner sobj = new Scanner(System.in);

        System.out.println("Enter the name of folder: ");
        String folderName = sobj.nextLine();

        System.out.println("Enter the name of packed file: ");
        String packName = sobj.nextLine();

        Packer pobj = new Packer(folderName, packName);
        pobj.packFiles();

        sobj.close();
    }
}
