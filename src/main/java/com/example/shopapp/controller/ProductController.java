package com.example.shopapp.controller;

import com.example.shopapp.dtos.request.ProductDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("api/v1/products")
public class ProductController {

    @PostMapping(value = "", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> addProduct(
            @Valid @ModelAttribute ProductDTO productDTO,
            BindingResult bindingResult
//            @RequestPart("file") MultipartFile file
            ) {
        try {
            if (bindingResult.hasErrors()) {
                List<String> errorMessages = bindingResult.getFieldErrors()
                        .stream()
                        .map(FieldError::getDefaultMessage)
                        .toList();
                return ResponseEntity.badRequest().body(errorMessages);
            }

            List<MultipartFile> files = productDTO.getFiles();

            files = files == null ? new ArrayList<MultipartFile>() : files;

            for (MultipartFile file : files
                 ) {
//thêm đoạn này để nếu POST sản phẩm mà có trường file: "" thì vẫn cho POST k bị trả ra "file must be an image"
                if(file.getSize()==0) continue;

                // check kích thước và định dạng
                if(file!= null) {
                    // Bước check kích thước file
                    if(file.getSize()>10*1024*1024){ //kích thước >10MB
//                throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "File too large! Maximum size is 10MB"); có thể dùng cái dưới
                        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body("File too large! Maximum size is 10MB");
                    }
                    // Bước check định dạng
                    String ContentType = file.getContentType(); // lấy định dạng => rồi mang định dạng đi check
                    if(ContentType == null || !ContentType.startsWith("image/")){
                        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body("File must be an image");
                    }
                    //QUA VIỆC CHECK => FILE ỔN ĐI THỰC HIỆN VIỆC SAVE FILE VÀ UPDATE FIELD THUMBNAIL TRONG DTO
                    String fileName = saveFile(file); //saveFile() vừa lưu file vào folder uploads và trả về tên file mới
                    //set thumbnail cho productDTO
                    //productDTO.setThumbnail(fileName);
//Lưu vào đối tượng product trong DB => sẽ làm sau
//thực chất là lưu vào bảng product_images
                }
            }
            return ResponseEntity.ok("add product "+productDTO.getName()+" "+productDTO.getPrice());

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // giá trị hàm trả về 1 String. 1 sâu kí tự tức là tên file sau khi lưu
    // đầu vào là cái MultipartFile file ở trên
    // Nếu bị lỗi thì ném ra IOException
    public String saveFile(MultipartFile file) throws IOException {
            //lấy ten file goc
            String originalName = file.getOriginalFilename();
            // tên file gốc được clean
            String newName = StringUtils.cleanPath(originalName);
            // tạo 1 tên file duy nhât từ tên file gốc được clean
            String randomUUIDFileName = UUID.randomUUID().toString() + "_" + newName;
            // đường dẫn đến folder ta muốn save file
            Path uploadDir = Paths.get("uploads");
            // check có folder uploads không có thì create
            if(!Files.exists(uploadDir)){
                Files.createDirectories(uploadDir);
            }
            // đường dẫn đầy đủ của file = tên thư mục + tên file duy nhất được tạo
            Path destination = Paths.get(uploadDir.toString(), randomUUIDFileName);

            // mở InputStream từ file => tạo 1 luồng đọc dữ liệu nhị phân của file upload
            // => java mới đọc được từng byte và ghi từng byte xuống ổ cứng
            InputStream inputStream = file.getInputStream(); //
            // copy file vào thư mục đã chỉ định
            Files.copy(inputStream, destination, StandardCopyOption.REPLACE_EXISTING);
            // trả về tên file mới duy nhất (k bao gồm tên folder
            return randomUUIDFileName;
    }
    @GetMapping("")
    public ResponseEntity<String> getAllProducts(
            @RequestParam("page") int page,
            @RequestParam("limit") int limit
    ) {
        return ResponseEntity.ok("getProducts here");
    }

    @GetMapping("/{id}")
    public ResponseEntity<String> getProductById(
            @PathVariable("id") String productId){
        return ResponseEntity.ok("get product with id: "+productId);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.OK).body("delete product with id: "+id);
    }



}
