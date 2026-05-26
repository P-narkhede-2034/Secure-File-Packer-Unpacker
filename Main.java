import securepack.Packer;
import securepack.Unpacker;

import java.io.*;
import java.util.*;

// ─────────────────────────────────────────────────────────────────
//  Main.java  –  Menu-driven CLI entry point
//
//  Project layout:
//    securepack/
//      Packer.java    ← packs .txt files into one encrypted file
//      Unpacker.java  ← restores .txt files from a pack file
//    Main.java        ← this file  (only menu + routing logic)
//
//  Compile :  javac securepack\Packer.java securepack\Unpacker.java Main.java
//  Run     :  java Main
// ─────────────────────────────────────────────────────────────────
class Main
{
    // ── ANSI colour codes ────────────────────────────────────────
    static final String RESET  = "\u001B[0m";
    static final String CYAN   = "\u001B[36m";
    static final String GREEN  = "\u001B[32m";
    static final String YELLOW = "\u001B[33m";
    static final String RED    = "\u001B[31m";
    static final String BOLD   = "\u001B[1m";

    // ── Box inner visible width (chars between │ borders) ────────
    static final int W = 40;

    // ════════════════════════════════════════════════════════════
    //  Entry Point
    // ════════════════════════════════════════════════════════════
    public static void main(String[] args)
    {
        Scanner sc     = new Scanner(System.in);
        int     choice = -1;

        printBanner();

        do
        {
            printMenu();

            System.out.print(CYAN + "  Enter your choice : " + RESET);
            String input = sc.nextLine().trim();

            if (!input.matches("[0-9]+"))
            {
                System.out.println(RED + "\n  [!] Invalid input. Please enter a number.\n" + RESET);
                continue;
            }

            choice = Integer.parseInt(input);

            switch (choice)
            {
                case 1 : handlePack(sc);          break;
                case 2 : handleUnpack(sc);        break;
                case 3 : handleListContents(sc);  break;
                case 4 : printHelp();             break;
                case 0 :
                    System.out.println(YELLOW + "\n  Goodbye! Exiting Secure File Packer.\n" + RESET);
                    break;
                default:
                    System.out.println(RED + "\n  [!] Invalid choice. Select a number from the menu.\n" + RESET);
            }

        } while (choice != 0);

        sc.close();
    }

    // ════════════════════════════════════════════════════════════
    //  Banner
    // ════════════════════════════════════════════════════════════
    static void printBanner()
    {
        System.out.println();
        System.out.println(CYAN + BOLD +
            "  ╔══════════════════════════════════════════════╗\n" +
            "  ║     SECURE FILE PACKER / UNPACKER  v1.0      ║\n" +
            "  ║   Pack & encrypt .txt files with XOR cipher  ║\n" +
            "  ╚══════════════════════════════════════════════╝"
            + RESET);
        System.out.println();
    }

    // ════════════════════════════════════════════════════════════
    //  Menu
    //  menuRow() keeps the right │ perfectly aligned by computing
    //  padding from visible character count only (no ANSI bytes).
    // ════════════════════════════════════════════════════════════
    static void printMenu()
    {
        String bar = "─".repeat(W + 2);

        System.out.println(BOLD + "  ┌" + bar + "┐" + RESET);
        System.out.println(BOLD + "  │" + centre("MAIN MENU", W + 2) + "│" + RESET);
        System.out.println(BOLD + "  ├" + bar + "┤" + RESET);
        System.out.println("  │" + menuRow(GREEN + "1." + RESET, "Pack files from a folder")      + "│");
        System.out.println("  │" + menuRow(GREEN + "2." + RESET, "Unpack files from a pack file") + "│");
        System.out.println("  │" + menuRow(GREEN + "3." + RESET, "List contents of a pack file")  + "│");
        System.out.println("  │" + menuRow(GREEN + "4." + RESET, "Help / How it works")           + "│");
        System.out.println("  │" + menuRow(RED   + "0." + RESET, "Exit")                          + "│");
        System.out.println(BOLD + "  └" + bar + "┘" + RESET);
    }

    /**
     * Builds one menu row whose VISIBLE width is exactly (W+2).
     * Visible layout inside the │...│ :
     *   "  N.  <label><padding>  "
     *    ^^         ^^
     *    2 spaces   2 trailing spaces
     */
    static String menuRow(String colourNum, String label)
    {
        // visible chars = 2 + 2 + 2 + label.length() + pad + 2 = W+2
        int pad    = (W + 2) - (2 + 2 + 2 + label.length() + 2);
        String sp  = pad > 0 ? " ".repeat(pad) : "";
        return "  " + colourNum + "  " + label + sp + "  ";
    }

    /** Centre a plain string inside a field of given visible width. */
    static String centre(String s, int width)
    {
        int total = width - s.length();
        int left  = total / 2;
        int right = total - left;
        return " ".repeat(Math.max(0, left)) + s + " ".repeat(Math.max(0, right));
    }

    // ════════════════════════════════════════════════════════════
    //  Option 1 – Pack  (delegates to securepack.Packer)
    // ════════════════════════════════════════════════════════════
    static void handlePack(Scanner sc)
    {
        System.out.println(CYAN + "\n  ── PACK FILES ─────────────────────────────\n" + RESET);

        System.out.print("  Source folder path   : ");
        String folderName = sc.nextLine().trim();

        System.out.print("  Output pack filename : ");
        String packName = sc.nextLine().trim();

        if (folderName.isEmpty() || packName.isEmpty())
        {
            System.out.println(RED + "\n  [!] Folder and pack name cannot be empty.\n" + RESET);
            return;
        }

        File packFile = new File(packName);
        if (packFile.exists())
        {
            System.out.print(YELLOW + "  [?] \"" + packName + "\" already exists. Overwrite? (y/n) : " + RESET);
            if (!sc.nextLine().trim().equalsIgnoreCase("y"))
            {
                System.out.println("  Packing cancelled.\n");
                return;
            }
            packFile.delete();
        }

        System.out.println();
        new Packer(folderName, packName).packFiles();      // ← securepack.Packer
        System.out.println();
    }

    // ════════════════════════════════════════════════════════════
    //  Option 2 – Unpack  (delegates to securepack.Unpacker)
    // ════════════════════════════════════════════════════════════
    static void handleUnpack(Scanner sc)
    {
        System.out.println(CYAN + "\n  ── UNPACK FILES ───────────────────────────\n" + RESET);

        System.out.print("  Pack file path : ");
        String packFileName = sc.nextLine().trim();

        if (packFileName.isEmpty())
        {
            System.out.println(RED + "\n  [!] Pack file name cannot be empty.\n" + RESET);
            return;
        }

        System.out.println();
        new Unpacker(packFileName).unpackFiles();          // ← securepack.Unpacker
        System.out.println();
    }

    // ════════════════════════════════════════════════════════════
    //  Option 3 – List pack contents (no extraction)
    // ════════════════════════════════════════════════════════════
    static void handleListContents(Scanner sc)
    {
        System.out.println(CYAN + "\n  ── LIST PACK CONTENTS ─────────────────────\n" + RESET);

        System.out.print("  Pack file path : ");
        String packFileName = sc.nextLine().trim();

        if (packFileName.isEmpty())
        {
            System.out.println(RED + "\n  [!] Pack file name cannot be empty.\n" + RESET);
            return;
        }

        File packFile = new File(packFileName);
        if (!packFile.exists())
        {
            System.out.println(RED + "\n  [ERR] \"" + packFileName + "\" not found.\n" + RESET);
            return;
        }

        FileInputStream fis = null;
        try
        {
            fis = new FileInputStream(packFile);
            byte[] headerBytes = new byte[100];
            int    count       = 0;

            System.out.println();
            System.out.printf("  %-38s %12s%n", "File Name", "Size (bytes)");
            System.out.println("  " + "─".repeat(52));

            while (fis.read(headerBytes, 0, 100) != -1)
            {
                String   header   = new String(headerBytes).trim();
                String[] tokens   = header.split(" ");
                String   fileName = tokens[0];
                int      fileSize = Integer.parseInt(tokens[1]);

                System.out.printf("  %-38s %12d%n", fileName, fileSize);

                // Skip encrypted bytes without extracting
                long remaining = fileSize;
                while (remaining > 0)
                {
                    long skipped = fis.skip(remaining);
                    if (skipped <= 0) break;
                    remaining -= skipped;
                }
                count++;
            }

            System.out.println("  " + "─".repeat(52));
            System.out.println("  Total : " + count + " file(s)\n");
        }
        catch (IOException e)
        {
            System.out.println(RED + "\n  [ERR] Could not read pack file.\n" + RESET);
        }
        finally
        {
            try { if (fis != null) fis.close(); }
            catch (IOException e) { /* ignore */ }
        }
    }

    // ════════════════════════════════════════════════════════════
    //  Option 4 – Help
    // ════════════════════════════════════════════════════════════
    static void printHelp()
    {
        System.out.println(CYAN + "\n  ── HOW IT WORKS ───────────────────────────\n" + RESET);

        System.out.println("  " + BOLD + "PACK (Option 1)" + RESET);
        System.out.println("  ───────────────");
        System.out.println("  • Scans a folder for all .txt files.");
        System.out.println("  • Writes a 100-byte header per file (name + size).");
        System.out.println("  • Encrypts content with XOR key 0x11.");
        System.out.println("  • Merges everything into one pack file.");

        System.out.println();
        System.out.println("  " + BOLD + "UNPACK (Option 2)" + RESET);
        System.out.println("  ─────────────────");
        System.out.println("  • Reads each header from the pack file.");
        System.out.println("  • Decrypts bytes with XOR and restores .txt files.");

        System.out.println();
        System.out.println("  " + BOLD + "LIST CONTENTS (Option 3)" + RESET);
        System.out.println("  ────────────────────────");
        System.out.println("  • Shows filenames + sizes stored inside a pack file.");
        System.out.println("  • Nothing is extracted to disk.");

        System.out.println();
        System.out.println("  " + BOLD + "Package used : securepack" + RESET);
        System.out.println("    securepack.Packer   ← PackerFile.java");
        System.out.println("    securepack.Unpacker ← UnpackerFile.java");
        System.out.println();
    }
}
