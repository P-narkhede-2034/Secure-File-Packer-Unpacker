import java.io.*;
import java.util.*;

class Unpacker
{
    private String packFileName;
    private final byte key = 0x11;

    public Unpacker(String packFileName)
    {
        this.packFileName = packFileName;
    }

    public void unpackFiles()
    {
        File packFile = new File(packFileName);

        if(!packFile.exists())
        {
            System.out.println("Error: There is no such packed file.");
            return;
        }

        FileInputStream fis = null;

        try
        {
            fis = new FileInputStream(packFile);

            byte[] headerBytes = new byte[100];
            int bytesRead;

            while((bytesRead = fis.read(headerBytes, 0, 100)) != -1)
            {
                String header = new String(headerBytes).trim();
                String[] tokens = header.split(" ");

                String fileName = tokens[0];
                int fileSize = Integer.parseInt(tokens[1]);

                System.out.println("File name: " + fileName);
                System.out.println("File size: " + fileSize);

                extractSingleFile(fis, fileName, fileSize);
            }
        }
        catch(FileNotFoundException e)
        {
            System.out.println("Packed file cannot be opened.");
        }
        catch(IOException e)
        {
            System.out.println("I/O error occurred while unpacking.");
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
                System.out.println("Error while closing packed file.");
            }
        }
    }

    private void extractSingleFile(FileInputStream fis, String fileName, int fileSize)
    {
        FileOutputStream fos = null;

        try
        {
            File outputFile = new File(fileName);
            outputFile.createNewFile();

            fos = new FileOutputStream(outputFile);

            byte[] buffer = new byte[fileSize];

            fis.read(buffer, 0, fileSize);

            // Decryption logic
            for(int i = 0; i < fileSize; i++)
            {
                buffer[i] = (byte)(buffer[i] ^ key);
            }

            fos.write(buffer, 0, fileSize);
        }
        catch(FileNotFoundException e)
        {
            System.out.println("Cannot create output file: " + fileName);
        }
        catch(IOException e)
        {
            System.out.println("Error while extracting file: " + fileName);
        }
        finally
        {
            try
            {
                if(fos != null)
                    fos.close();
            }
            catch(IOException e)
            {
                System.out.println("Error while closing output file.");
            }
        }
    }
}

class UnpackerFile
{
    public static void main(String[] args)
    {
        Scanner sobj = new Scanner(System.in);

        System.out.println("Enter the name of packed file: ");
        String fileName = sobj.nextLine();

        Unpacker uobj = new Unpacker(fileName);
        uobj.unpackFiles();

        sobj.close();
    }
}
