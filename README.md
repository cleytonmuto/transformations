# 🎨 RGB Image Transformation Application

A comprehensive Java web application for advanced image processing, transformation, encryption, and filtering. This application provides 10 powerful functionalities for manipulating images through various techniques including RGB channel decomposition, encryption algorithms, frequency domain transformations, and image filtering.

## 📋 Table of Contents

- [Features](#features)
- [Technologies](#technologies)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Usage](#usage)
- [API Endpoints](#api-endpoints)
- [Project Structure](#project-structure)
- [Configuration](#configuration)
- [Features Details](#features-details)
- [Dependencies](#dependencies)
- [Building and Deployment](#building-and-deployment)
- [License](#license)

## ✨ Features

The application provides 10 comprehensive image transformation functionalities:

1. **RGB Channel Decomposition** - Decompose images into separate Red, Green, and Blue channel images
2. **RGB Channel Reconstruction** - Reconstruct original images from RGB channel components
3. **Color Inversion** - Create negative/photo-negative effects by inverting colors
4. **XOR Encryption** - Encrypt images using random pixel generation and XOR operations
5. **XOR Decryption** - Decrypt XOR-encrypted images to recover originals
6. **ChaCha20 Encryption** - Encrypt images using ChaCha20 stream cipher algorithm
7. **ChaCha20 Decryption** - Decrypt ChaCha20-encrypted images
8. **DFT Decomposition** - Decompose images using Discrete Fourier Transform (frequency domain)
9. **DFT Reconstruction** - Reconstruct images from DFT decomposition using Inverse DFT
10. **Image Filtering** - Apply 5 different filters: Blur, Edge Detection, Sharpening, Low-Pass, and High-Pass

## 🛠 Technologies

- **Java 25** - Programming language
- **Spring Boot 4.0.0** - Application framework
- **Spring Web MVC** - Web framework
- **Thymeleaf** - Template engine
- **Apache Commons Math 3.6.1** - Mathematical operations
- **JTransforms 3.1** - Fast Fourier Transform library
- **Maven** - Build tool and dependency management
- **Tomcat** - Application server (embedded/provided)

## 📦 Prerequisites

- **Java 25** or higher
- **Maven 3.6+**
- **Web browser** (Chrome, Firefox, Edge, Safari)

## 🚀 Installation

### 1. Clone the Repository

```bash
git clone <repository-url>
cd transformations
```

### 2. Build the Project

```bash
mvn clean install
```

### 3. Run the Application

#### Option A: Using Maven

```bash
mvn spring-boot:run
```

#### Option B: Using the Generated WAR File

```bash
java -jar target/transformations-0.0.1-SNAPSHOT.war
```

### 4. Access the Application

Open your web browser and navigate to:

```
http://localhost:8080
```

## 💻 Usage

The application features a modern tab-based interface. Simply:

1. **Select a tab** for the desired functionality
2. **Upload your image** or ZIP file (depending on the operation)
3. **Click the action button** to process
4. **Download the result** automatically

### Supported Image Formats

- **Input**: JPG, PNG, BMP, GIF
- **Output**: PNG (for images), ZIP (for multiple files)

## 🔌 API Endpoints

### Web Interface

- `GET /` - Main application page with tabbed interface

### Image Processing Endpoints

#### 1. RGB Channel Decomposition
- **Endpoint**: `POST /decompose`
- **Parameter**: `image` (MultipartFile)
- **Returns**: ZIP file containing `red_channel.png`, `green_channel.png`, `blue_channel.png`

#### 2. RGB Channel Reconstruction
- **Endpoint**: `POST /reconstruct`
- **Parameter**: `zipFile` (MultipartFile)
- **Returns**: PNG image file
- **Requirements**: ZIP must contain 3 PNG images with "red", "green", "blue" in filenames

#### 3. Color Inversion
- **Endpoint**: `POST /invert`
- **Parameter**: `image` (MultipartFile)
- **Returns**: PNG image file with inverted colors

#### 4. XOR Encryption
- **Endpoint**: `POST /xor-encrypt`
- **Parameter**: `image` (MultipartFile)
- **Returns**: ZIP file containing `random_image.png` and `xored_image.png`

#### 5. XOR Decryption
- **Endpoint**: `POST /xor-decrypt`
- **Parameter**: `zipFile` (MultipartFile)
- **Returns**: PNG image file
- **Requirements**: ZIP must contain random and XORed images

#### 6. ChaCha20 Encryption
- **Endpoint**: `POST /chacha20-encrypt`
- **Parameter**: `image` (MultipartFile)
- **Returns**: ZIP file containing encrypted image, key, and nonce

#### 7. ChaCha20 Decryption
- **Endpoint**: `POST /chacha20-decrypt`
- **Parameter**: `zipFile` (MultipartFile)
- **Returns**: PNG image file
- **Requirements**: ZIP must contain encrypted image, `key.txt`, and `nonce.txt`

#### 8. DFT Decomposition
- **Endpoint**: `POST /dft-decompose`
- **Parameter**: `image` (MultipartFile)
- **Returns**: ZIP file containing magnitude and phase binary files for each RGB channel
- **Contents**: 
  - `red_magnitude.bin`, `green_magnitude.bin`, `blue_magnitude.bin`
  - `red_phase.bin`, `green_phase.bin`, `blue_phase.bin`
  - `dimensions.txt`

#### 9. DFT Reconstruction
- **Endpoint**: `POST /dft-reconstruct`
- **Parameter**: `zipFile` (MultipartFile)
- **Returns**: PNG image file
- **Requirements**: ZIP must contain all magnitude, phase binary files, and dimensions.txt

#### 10. Image Filtering
- **Endpoint**: `POST /apply-filters`
- **Parameter**: `image` (MultipartFile)
- **Returns**: ZIP file containing 5 filtered images:
  - `blur_filtered.png`
  - `edge_detection_filtered.png`
  - `sharp_filtered.png`
  - `lowpass_filtered.png`
  - `highpass_filtered.png`

## 📁 Project Structure

```
transformations/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── br/com/superbiam/transformations/
│   │   │       ├── controller/
│   │   │       │   └── ImageController.java      # REST endpoints
│   │   │       ├── service/
│   │   │       │   └── ImageService.java          # Business logic
│   │   │       ├── ServletInitializer.java        # Servlet configuration
│   │   │       └── TransformationsApplication.java # Main application class
│   │   └── resources/
│   │       ├── application.properties             # Configuration
│   │       ├── static/                            # Static resources
│   │       └── templates/
│   │           └── index.html                     # Main UI template
│   └── test/
│       └── java/
│           └── br/com/superbiam/transformations/
│               └── TransformationsApplicationTests.java
├── pom.xml                                         # Maven configuration
└── README.md                                       # This file
```

## ⚙️ Configuration

### Application Properties

The application configuration is located in `src/main/resources/application.properties`:

```properties
spring.application.name=transformations

# File upload configuration
spring.servlet.multipart.enabled=true
spring.servlet.multipart.max-file-size=500MB
spring.servlet.multipart.max-request-size=500MB
```

### Customization

- **File Upload Size**: Adjust `max-file-size` and `max-request-size` for larger images
- **Port**: Default port is 8080. Change by adding `server.port=YOUR_PORT` to `application.properties`

## 📚 Features Details

### 1. RGB Channel Decomposition
Separates an image into three grayscale images, each representing one RGB channel. Useful for color analysis and channel-specific processing.

### 2. RGB Channel Reconstruction
Combines three RGB channel images back into the original color image. Requires all three channels with matching dimensions.

### 3. Color Inversion
Creates a photo-negative effect by inverting each RGB channel value (255 - value). Useful for creating artistic effects.

### 4. XOR Encryption
Generates a random image with the same dimensions and XORs it pixel-by-pixel with the original. The XOR operation is reversible, making it suitable for simple encryption.

### 5. XOR Decryption
Reconstructs the original image by XORing the encrypted image with the random image. Requires both images from the encryption process.

### 6. ChaCha20 Encryption
Uses the ChaCha20 stream cipher to generate a cryptographically secure keystream, which is XORed with image pixels. Provides strong encryption with randomly generated 256-bit keys and 96-bit nonces.

### 7. ChaCha20 Decryption
Decrypts ChaCha20-encrypted images using the stored key and nonce. The keystream is regenerated and XORed to recover the original image.

### 8. DFT Decomposition
Applies 2D Discrete Fourier Transform to convert images from spatial domain to frequency domain. Extracts magnitude (amplitude spectrum) and phase information for each RGB channel. Data is stored as binary double arrays for full precision.

### 9. DFT Reconstruction
Reconstructs images from frequency domain data using Inverse DFT. Combines magnitude and phase information to recover the original image with high precision.

### 10. Image Filtering
Applies five different convolution-based filters:
- **Blur**: Gaussian blur (5×5 kernel) for smoothing
- **Edge Detection**: Sobel operator for detecting edges
- **Sharpening**: Unsharp mask (3×3 kernel) for enhancing details
- **Low-Pass**: Box blur to remove high frequencies
- **High-Pass**: Edge enhancement by removing low frequencies

## 📦 Dependencies

### Core Dependencies

- **spring-boot-starter-webmvc** - Spring Web MVC framework
- **spring-boot-starter-thymeleaf** - Thymeleaf template engine
- **spring-boot-starter-tomcat** - Embedded Tomcat server (provided scope)

### Processing Libraries

- **commons-math3** (3.6.1) - Mathematical operations and utilities
- **JTransforms** (3.1) - Fast Fourier Transform implementation for 2D DFT

### Development Tools

- **lombok** - Reduces boilerplate code
- **spring-boot-starter-webmvc-test** - Testing support

## 🏗 Building and Deployment

### Build WAR File

```bash
mvn clean package
```

The WAR file will be generated in `target/transformations-0.0.1-SNAPSHOT.war`

### Deploy to External Tomcat

1. Copy the WAR file to Tomcat's `webapps` directory
2. Start Tomcat server
3. Access the application at `http://localhost:8080/transformations-0.0.1-SNAPSHOT`

### Run as Standalone Application

```bash
java -jar target/transformations-0.0.1-SNAPSHOT.war
```

## 🔒 Security Considerations

- **ChaCha20 Encryption**: Uses cryptographically secure random number generation
- **File Upload Limits**: Configured to prevent DoS attacks via large file uploads
- **Input Validation**: All endpoints validate file types and sizes
- **Error Handling**: Comprehensive error handling prevents information leakage

## 🎯 Use Cases

- **Image Analysis**: RGB channel decomposition for color analysis
- **Image Encryption**: Secure image encryption using ChaCha20
- **Frequency Domain Processing**: DFT for frequency-based image analysis
- **Image Enhancement**: Filtering for noise reduction, sharpening, and edge detection
- **Educational Purposes**: Understanding image processing algorithms
- **Artistic Effects**: Color inversion and filtering for creative applications

## 🐛 Troubleshooting

### File Upload Errors

- **"Max file size exceeded"**: Increase `max-file-size` in `application.properties`
- **"File type not supported"**: Ensure image is JPG, PNG, BMP, or GIF format

### DFT Reconstruction Issues

- **Black image**: Ensure all binary files are present in the ZIP
- **Blurred result**: This was fixed by using binary double arrays instead of 8-bit images

### Memory Issues

- For very large images, consider increasing JVM heap size: `java -Xmx2g -jar ...`

## 📝 Notes

- DFT decomposition files can be large (up to several hundred MB for high-resolution images)
- All image processing is performed server-side
- Original images are not stored on the server
- Processing time increases with image size

## 👥 Author

**Superbiam**

## 📄 License

This project is provided as-is for educational and research purposes.

---

**Version**: 0.0.1-SNAPSHOT  
**Last Updated**: 2024

