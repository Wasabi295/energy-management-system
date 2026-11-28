package ro.tuc.ds2026.device.entities;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.UUID;

// copie locala a userului din user-service, pentru a putea tine evidenta userilor si a device-urilor lor

@Entity
@Table(name = "users")
public class UserReference implements Serializable {

    private static final long serialVersionUID = 1L;

    
    @Id
    private UUID id;

    public UserReference() {
    }

    public UserReference(UUID id) {
        this.id = id;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }
}
