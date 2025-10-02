package test2;

import annotation.AutoScan;
import annotation.Component;

@Component
public class UserService {

    @AutoScan
    private UserRepository userRepository;

    public void test(){
        System.out.println(userRepository.getUserData());
    }
}
