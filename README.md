# 📦 Secure File Packer / Unpacker

> A menu-driven Java CLI tool that **packs multiple `.txt` files** into a single encrypted archive file, and **unpacks** them back — using XOR cipher encryption.

---

## 📁 Project Structure

```
Secure-File-Packer-Unpacker/
│
├── securepack/                  ← Java package (compiled .class files live here)
│   ├── Packer.class             ← compiled from PackerFile.java  (see reference below)
│   └── Unpacker.class           ← compiled from UnpackerFile.java (see reference below)
│
├── Main.java                    ← Entry point — menu-driven CLI
├── PackerFile.java              ← 📌 Reference source for Packer logic
├── UnpackerFile.java            ← 📌 Reference source for Unpacker logic                 
└── README.md                    ← This file
```

> [!IMPORTANT]
> `PackerFile.java` and `UnpackerFile.java` are kept as **reference/documentation files**.
> The actual compiled classes used at runtime live inside the `securepack/` package as `.class` files.
> `Main.java` imports them with `import securepack.Packer` and `import securepack.Unpacker`.

---

## ⚙️ Setup & Requirements

| Requirement | Version |
|-------------|---------|
| Java JDK    | 8 or above |
| OS          | Windows / Linux / macOS |

### ✅ Step 1 — Clone or Download

```bash
git clone https://github.com/your-username/Secure-File-Packer-Unpacker.git
cd Secure-File-Packer-Unpacker
```

### ✅ Step 2 — Run

```bash
java Main.java
```

---

## 🖥️ How to Interact — Full Walkthrough

When you run `java Main`, you will see:

```
  ╔══════════════════════════════════════════════╗
  ║     SECURE FILE PACKER / UNPACKER  v1.0      ║
  ║   Pack & encrypt .txt files with XOR cipher  ║
  ╚══════════════════════════════════════════════╝

  ┌──────────────────────────────────────────┐
  │                MAIN MENU                 │
  ├──────────────────────────────────────────┤
  │  1.  Pack files from a folder            │
  │  2.  Unpack files from a pack file       │
  │  3.  List contents of a pack file        │
  │  4.  Help / How it works                 │
  │  0.  Exit                                │
  └──────────────────────────────────────────┘
  Enter your choice :
```

---

### 🟢 Option 1 — Pack Files

**What it does:** Scans a folder, picks all `.txt` files, encrypts them, and merges into one pack file.

**Input / Output:**

```
  Enter your choice : 1

  ── PACK FILES ─────────────────────────────

  Source folder path   : C:\Users\Pranav\Desktop\mytexts
  Output pack filename : output.pack

  Total files found : 3
  Packing  --> notes.txt
  Packing  --> diary.txt
  Packing  --> todo.txt
  [OK] Packed 3 file(s) into "output.pack".
```

> [!TIP]
> If the output pack file already exists, the tool will ask before overwriting:
> ```
>   [?] "output.pack" already exists. Overwrite? (y/n) : y
> ```

---

### 🟢 Option 2 — Unpack Files

**What it does:** Reads an encrypted pack file, decrypts each file, and restores the original `.txt` files in the current directory.

**Input / Output:**

```
  Enter your choice : 2

  ── UNPACK FILES ───────────────────────────

  Pack file path : output.pack

  Extracting --> notes.txt  (142 bytes)
  Extracting --> diary.txt  (87 bytes)
  Extracting --> todo.txt   (56 bytes)
  [OK] Extracted 3 file(s) successfully.
```

---

### 🟢 Option 3 — List Contents of a Pack File

**What it does:** Peeks inside a pack file and shows all stored file names and sizes — **without extracting anything**.

**Input / Output:**

```
  Enter your choice : 3

  ── LIST PACK CONTENTS ─────────────────────

  Pack file path : output.pack

  File Name                              Size (bytes)
  ────────────────────────────────────────────────────
  notes.txt                                       142
  diary.txt                                        87
  todo.txt                                         56
  ────────────────────────────────────────────────────
  Total : 3 file(s)
```

---

### 🟢 Option 4 — Help

Prints a quick in-app explanation of how everything works.

---

### 🔴 Option 0 — Exit

```
  Enter your choice : 0

  Goodbye! Exiting Secure File Packer.
```

---

## 🔬 Internal Implementation — How It Works

### Architecture Overview

```
java Main
    │
    ├─── printBanner()       ← Shows the title box on startup
    ├─── printMenu()         ← Draws the bordered menu
    │
    ├─── handlePack()        ── asks folder + pack name
    │         └──────────────── new Packer(folder, packName).packFiles()
    │                                        ↑
    │                              securepack.Packer  (PackerFile.java)
    │
    ├─── handleUnpack()      ── asks pack file name
    │         └──────────────── new Unpacker(packFile).unpackFiles()
    │                                        ↑
    │                              securepack.Unpacker  (UnpackerFile.java)
    │
    └─── handleListContents() ── reads only headers, skips data bytes
```

---

### 📦 Pack File Binary Format

Every file inside a pack is stored as two sections back-to-back:

```
┌────────────────────────────────────────────────────────────────────┐
│  HEADER  (always exactly 100 bytes)                                │
│  ─────────────────────────────────────────────────────────────────│
│  "filename.txt 142                                               " │
│   ^─file name  ^─file size in bytes   ^─padding spaces to 100     │
├────────────────────────────────────────────────────────────────────┤
│  DATA  (file size bytes, XOR encrypted)                            │
│  ─────────────────────────────────────────────────────────────────│
│  byte[0] ^ 0x11, byte[1] ^ 0x11, byte[2] ^ 0x11, ...             │
└────────────────────────────────────────────────────────────────────┘
         ↑ this block repeats for every .txt file in the folder
```

For example, if you pack 3 files:

```
[Header: notes.txt 142...][142 encrypted bytes]
[Header: diary.txt 87.... ][87  encrypted bytes]
[Header: todo.txt 56..... ][56  encrypted bytes]
```

---

### 🔐 XOR Encryption / Decryption

Both `Packer` and `Unpacker` use the **same XOR key: `0x11` (decimal 17)**.

XOR is self-inverse — the same operation encrypts and decrypts:

```
Encrypt:  cipher_byte  = original_byte ^ 0x11
Decrypt:  original_byte = cipher_byte  ^ 0x11
```

**Code reference** — from [`PackerFile.java`](PackerFile.java) (Packer logic):

```java
// Encryption — inside packSingleFile()
for (int i = 0; i < bytesRead; i++)
{
    buffer[i] = (byte)(buffer[i] ^ key);   // key = 0x11
}
fos.write(buffer, 0, bytesRead);
```

**Code reference** — from [`UnpackerFile.java`](UnpackerFile.java) (Unpacker logic):

```java
// Decryption — inside extractSingleFile()
for (int i = 0; i < fileSize; i++)
{
    buffer[i] = (byte)(buffer[i] ^ key);   // same key = 0x11
}
fos.write(buffer, 0, fileSize);
```

---

### 📄 Packer — Internal Logic (Reference: `PackerFile.java`)

```java
public void packFiles()
{
    File folder = new File(folderName);          // 1. Open the folder

    File[] fileList = folder.listFiles();        // 2. List all files

    for (File file : fileList)
    {
        if (file.getName().endsWith(".txt"))     // 3. Filter only .txt
            packSingleFile(file, fos);           // 4. Pack each one
    }
}

private void packSingleFile(File file, FileOutputStream fos)
{
    // 5. Build 100-byte header: "filename.txt 142<spaces...>"
    String header = file.getName() + " " + file.length();
    while (header.length() < 100) header += " ";
    fos.write(header.getBytes(), 0, 100);

    // 6. Read file bytes in 1024-byte chunks
    while ((bytesRead = fis.read(buffer)) != -1)
    {
        // 7. XOR-encrypt each byte
        for (int i = 0; i < bytesRead; i++)
            buffer[i] = (byte)(buffer[i] ^ key);

        fos.write(buffer, 0, bytesRead);         // 8. Write to pack
    }
}
```

---

### 📄 Unpacker — Internal Logic (Reference: `UnpackerFile.java`)

```java
public void unpackFiles()
{
    fis = new FileInputStream(packFile);
    byte[] headerBytes = new byte[100];

    while (fis.read(headerBytes, 0, 100) != -1) // 1. Read next 100-byte header
    {
        String header   = new String(headerBytes).trim();
        String[] tokens = header.split(" ");

        String fileName = tokens[0];             // 2. Parse filename
        int    fileSize = Integer.parseInt(tokens[1]); // 3. Parse file size

        extractSingleFile(fis, fileName, fileSize);    // 4. Extract
    }
}

private void extractSingleFile(FileInputStream fis, String fileName, int fileSize)
{
    byte[] buffer = new byte[fileSize];
    fis.read(buffer, 0, fileSize);               // 5. Read exact bytes

    for (int i = 0; i < fileSize; i++)
        buffer[i] = (byte)(buffer[i] ^ key);    // 6. XOR-decrypt

    fos.write(buffer, 0, fileSize);              // 7. Write restored file
}
```

---


## 📌 Reference Source Files

These two files contain the **original hand-written logic** that was compiled into `securepack/Packer.class` and `securepack/Unpacker.class`:

| Reference File | Compiled Into | Contains |
|----------------|---------------|---------|
| [`PackerFile.java`](PackerFile.java) | `securepack/Packer.class` | `class Packer` — folder scan, header write, XOR encrypt |
| [`UnpackerFile.java`](UnpackerFile.java) | `securepack/Unpacker.class` | `class Unpacker` — header read, XOR decrypt, file restore |

> [!NOTE]
> These `.java` reference files are kept for documentation and future modification.
> If you ever need to rebuild the package, re-add the `package securepack;` declaration and `public` modifier to each class, recompile, and place the `.class` files back into the `securepack/` folder.

---

## 🐛 Error Messages

| Message | Cause |
|---------|-------|
| `[ERR] Folder "..." does not exist.` | The source folder path is wrong |
| `[ERR] Pack file cannot be opened.` | Pack file is missing or corrupted |
| `[!] No .txt files found.` | Folder exists but has no `.txt` files |
| `[ERR] Cannot create output file` | No write permission in current directory |
| `[!] Invalid input.` | You typed letters instead of a number at the menu |

---

## 👨‍💻 Author

**Pranav Narkhede**
