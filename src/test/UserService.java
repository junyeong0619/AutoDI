package test;

import annotation.AutoScan;
import annotation.Component;

@Component
public class UserService {

    @AutoScan
    UserRepositoryI userRepository;

    public void test(){
        userRepository.sayHello();
    }
}
