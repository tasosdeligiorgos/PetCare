package gr.hua.dit.petcare2.web.ui;

import gr.hua.dit.petcare2.core.model.Person;
import gr.hua.dit.petcare2.core.model.PersonType;
import gr.hua.dit.petcare2.core.repository.PersonRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class RegisterController {

    private final PersonRepository personRepository;
    private final PasswordEncoder passwordEncoder;

    public RegisterController(PersonRepository personRepository, PasswordEncoder passwordEncoder) {
        this.personRepository = personRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(@Valid @ModelAttribute("form") RegisterForm form,
                                 BindingResult bindingResult,
                                 Model model) {

        if (personRepository.existsByUsername(form.getUsername())) {
            bindingResult.rejectValue("username", "duplicate", "Username already exists");
        }
        if (personRepository.existsByEmail(form.getEmail())) {
            bindingResult.rejectValue("email", "duplicate", "Email already exists");
        }

        if (bindingResult.hasErrors()) {
            return "register";
        }

        Person p = new Person();
        p.setFirstName(form.getFirstName());
        p.setLastName(form.getLastName());
        p.setEmail(form.getEmail());
        p.setUsername(form.getUsername());
        p.setPassword(passwordEncoder.encode(form.getPassword()));
        p.setPhoneNumber(form.getPhoneNumber());
        p.setAddress(form.getAddress());
        p.setPersonType(PersonType.OWNER);

        personRepository.save(p);

        return "redirect:/login?registered";
    }

    public static class RegisterForm {
        @NotBlank private String firstName;
        @NotBlank private String lastName;
        @Email @NotBlank private String email;
        @NotBlank private String username;
        @NotBlank private String password;
        @NotBlank private String phoneNumber;
        @NotBlank private String address;

        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getPhoneNumber() { return phoneNumber; }
        public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
    }
}
