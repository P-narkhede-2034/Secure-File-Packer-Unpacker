# 🔐 Secure File Packer & Unpacker

## 👨‍💻 Author
**Pranav Manoj Narkhede**  
Technology: **Java (File Handling + Encryption + I/O Streams)**  

---

# 📌 1. Project Overview

The **Secure File Packer & Unpacker** is a Java-based utility that:

- Packs multiple files from a folder into a single archive file
- Encrypts file data while packing
- Preserves metadata (file name & size)
- Unpacks and restores original files exactly as they were

This project simulates a simplified version of ZIP utilities but with:

- Custom archive format
- Custom header structure
- Basic encryption logic
- Full restoration capability

---

# 🎯 2. Project Objective

The main objectives of this project are:

✔ Combine multiple files into one file  
✔ Apply encryption during packing  
✔ Store file metadata (name + size)  
✔ Restore files exactly same as original  
✔ Learn Java File Handling & Streams  
✔ Understand header design and binary file structure  

---

# 🏗️ 3. Project Architecture

The project consists of:

## 🔹 1. PackerFile.java

Responsible for:

- Reading all files from a given folder
- Creating a single packed file
- Generating custom header for each file
- Encrypting file data
- Writing metadata + encrypted data into archive

---

## 🔹 2. UnpackerFile.java

Responsible for:

- Reading packed file
- Decoding header information
- Decrypting file data
- Recreating original files
- Restoring original file content

---

# 📂 4. Project Structure

```
Secure-File-Packer-Unpacker/
│
├── PackerFile.java
├── UnpackerFile.java
├── InputFiles/            (Folder to pack)
├── PackedFile.txt         (Generated archive)
├── README.md
```

---

# 🔐 5. Encryption Feature

While packing:

- File data is encrypted using a predefined key
- Byte-level manipulation is performed
- Data is stored securely in archive file

While unpacking:

- Encrypted bytes are decrypted
- Original content is restored exactly same

This ensures:

✔ Data protection  
✔ Basic security layer  
✔ Learning of encryption logic  

---

# 🧠 6. Custom Header Design

For each file, the packer stores:

- File Name
- File Size
- Header information
- Encrypted file content

This allows the unpacker to:

- Identify file boundaries
- Extract correct number of bytes
- Restore accurate file structure

---

# 🌟 7. Key Features

✅ Folder-based file packing  
✅ Multiple file support  
✅ Encryption & Decryption  
✅ Custom Archive Format  
✅ Metadata Preservation  
✅ Exact File Restoration  
✅ Java File I/O Streams  
✅ Binary File Handling  

---

# 🚀 8. How to Compile & Execute

## Step 1: Compile

```bash
javac PackerFile.java
javac UnpackerFile.java
```

---

## Step 2: Run Packer

```bash
java PackerFile InputFiles PackedFile.txt
```

This will:
- Read all files inside `InputFiles`
- Create `PackedFile.txt`
- Encrypt and pack all files

---

## Step 3: Run Unpacker

```bash
java UnpackerFile PackedFile.dat OutputFolder
```

This will:
- Read packed file
- Decrypt content
- Restore original files inside `OutputFolder`

---

# 🧪 9. Demo Example

### Packing

```
java PackerFile InputFiles PackedFile.dat
Packing completed successfully.
```

### Unpacking

```
java UnpackerFile PackedFile.dat OutputFolder
Unpacking completed successfully.
```

After unpacking:
All files are restored exactly same as original.

---

# 🛡️ 10. Data Integrity & Restoration

✔ File names remain same  
✔ File size remains same  
✔ Content remains unchanged  
✔ Supports multiple file types  
✔ No data corruption  

---

# 📚 11. Learning Outcomes

This project demonstrates:

- Java File Handling
- FileInputStream & FileOutputStream
- Byte-level operations
- Custom binary format design
- Metadata management
- Basic encryption implementation
- Folder traversal in Java
- Real-world utility development

---

