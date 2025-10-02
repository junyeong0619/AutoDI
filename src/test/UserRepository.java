package test;

import annotation.Component;

@Component
public class UserRepository implements UserRepositoryI {
    @Override
    public void sayHello() {
        System.out.println("Hello");
    }

    public String getUserData(){
        return "database user info";
    }
}
