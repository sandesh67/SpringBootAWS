package com.amazon.ec2.demo.springbootec2.controller;

import com.amazon.ec2.demo.springbootec2.User;
import com.amazon.ec2.demo.springbootec2.service.UserRespository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashSet;
import java.util.Set;

@RestController
@RequestMapping("/demo")
public class BasicController {

  @Autowired
  private UserRespository userRespository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  @RequestMapping(value = "/home", method = RequestMethod.GET)
  public String getHelloWorld() {
    // Check if user already exists
    if (!userRespository.existsByUsername("sandesh")) {
      User user = new User();
      user.setUsername("sandesh");
      user.setPassword(passwordEncoder.encode("sandesh123"));
      user.setName("Sandesh");
      user.setEmail("sandesh@example.com");
      user.setEnabled(true);
      user.setAccountNonExpired(true);
      user.setCredentialsNonExpired(true);
      user.setAccountNonLocked(true);
      
      Set<String> roles = new HashSet<>();
      roles.add("ROLE_USER");
      user.setRoles(roles);
      
      userRespository.save(user);
    }
    return "Hello Sandesh";
  }

  @RequestMapping(value = "/some", method = RequestMethod.GET)
  public String getHello(@RequestParam("par") String param) throws Exception {
    if (param.equals("test")) {
      throw new Exception("test");
    }
    return "Hello User";
  }
}
