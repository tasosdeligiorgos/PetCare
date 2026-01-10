package gr.hua.dit.petcare2.core.security;

import gr.hua.dit.petcare2.core.model.Person;
import gr.hua.dit.petcare2.core.repository.PersonRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final PersonRepository personRepository;

    public CustomUserDetailsService(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        Person p = personRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // ROLE_OWNER ή ROLE_VET
        String role = "ROLE_" + p.getPersonType().name();

        return User.withUsername(p.getUsername())
                .password(p.getPassword())
                .authorities(role)
                .build();
    }
}
