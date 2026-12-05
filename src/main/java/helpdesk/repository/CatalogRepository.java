package helpdesk.repository;
import helpdesk.model.*;
import java.util.List;
import java.util.Optional;

public interface CatalogRepository {
    List<Category> findAllCategories();
    Optional<Category> findCategoryById(long id);
    List<Department> findAllDepartments();
    Optional<Department> findDepartmentById(long id);
    void deactivateCategory(long id);
}
