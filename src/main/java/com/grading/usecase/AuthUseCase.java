package com.grading.usecase;

import java.lang.reflect.InaccessibleObjectException;

import org.mindrot.jbcrypt.BCrypt;

import com.grading.config.RepositoryConfig;
import com.grading.config.SessionConfig;
import com.grading.exceptions.InvalidCredentialsException;
import com.grading.models.Administrator;
import com.grading.models.Instructor;
import com.grading.models.Student;
import com.grading.models.User;
import com.grading.repo.IRepository;
import com.grading.security.Session;
import com.grading.usecase.interfaces.IAuthUseCase;

public class AuthUseCase implements IAuthUseCase {

    private final IRepository<Administrator> _Administrator = RepositoryConfig.admins;
    private final IRepository<Student> _Student = RepositoryConfig.students;
    private final IRepository<Instructor> _Instructor = RepositoryConfig.instructors;

    private final Session session = SessionConfig.session;

    @Override
    public Session auth(String email, String password) throws InvalidCredentialsException {
        User user = _Administrator.getFirstBy(Administrator::getEmail, email);
        if (user == null) {
            user = _Instructor.getFirstBy(Instructor::getEmail, email);
        }
        if (user == null) {
            user = _Student.getFirstBy(Student::getEmail, email);
        }
        if (user == null) {
            throw new InaccessibleObjectException("The email or password in Invalid");
        }

        boolean checkPassword = BCrypt.checkpw(password, user.getPassword());
        if (checkPassword == false) {
            throw new InaccessibleObjectException("The email or password in Invalid");
        }

        session.setUser(user);
        return session;
    }

    @Override
    public void logout() {
        session.logout();
    }
}
