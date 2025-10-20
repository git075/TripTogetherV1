package dev.anurag.TripTogether.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

@RestController
public class UserController {


}







/*

@RestController
@RequestMapping("/users")
public class UserController {

    @PostMapping("/create")
    public ResponseEntity<String> createUser(HttpServletRequest request) throws Exception {

        String contentType = request.getContentType();

        if (contentType == null) {
            return ResponseEntity.badRequest().body("Missing Content-Type");
        }

        if (contentType.contains("application/json")) {
            // Parse JSON using ObjectMapper
            ObjectMapper mapper = new ObjectMapper();
            User user = mapper.readValue(request.getInputStream(), User.class);
            return ResponseEntity.ok("User created (JSON): " + user.getName());
        }
        else if (contentType.contains("application/x-www-form-urlencoded")) {
            // Parse form fields
            String name = request.getParameter("name");
            String email = request.getParameter("email");
            return ResponseEntity.ok("User created (Form): " + name);
        }
        else if (contentType.contains("multipart/form-data")) {
            // Parse multipart (file + text fields)
            MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
            String name = multipartRequest.getParameter("name");
            MultipartFile file = multipartRequest.getFile("file");
            return ResponseEntity.ok("User created (Multipart): " + name +
                    ", File: " + (file != null ? file.getOriginalFilename() : "none"));
        }
        else {
            return ResponseEntity.badRequest().body("Unsupported Content-Type: " + contentType);
        }
    }
}

 */



