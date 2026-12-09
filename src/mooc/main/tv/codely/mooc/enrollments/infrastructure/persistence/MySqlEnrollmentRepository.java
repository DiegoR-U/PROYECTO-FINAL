package tv.codely.mooc.enrollments.infrastructure.persistence;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.transaction.annotation.Transactional;
import tv.codely.mooc.enrollments.domain.Enrollment;
import tv.codely.mooc.enrollments.domain.EnrollmentRepository;
import tv.codely.mooc.students.domain.StudentId;
import tv.codely.shared.domain.Service;
import tv.codely.shared.infrastructure.hibernate.HibernateRepository;

import java.util.List;

@Service
@Transactional("mooc-transaction_manager")
public class MySqlEnrollmentRepository extends HibernateRepository<Enrollment> implements EnrollmentRepository {

    public MySqlEnrollmentRepository(@Qualifier("mooc-session_factory") SessionFactory sessionFactory) {
        super(sessionFactory, Enrollment.class);
    }

    @Override
    public void save(Enrollment enrollment) {
        persist(enrollment);
    }

    @Override
    public List<Enrollment> searchByStudent(StudentId studentId) {
        return sessionFactory.getCurrentSession()
            .createQuery("FROM Enrollment e WHERE e.studentId.value = :studentId", Enrollment.class)
            .setParameter("studentId", studentId.value())
            .getResultList();
    }
}
