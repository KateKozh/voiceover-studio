package studio.repo;

import studio.model.Actor;
import studio.model.Assignment;
import studio.model.AudioFile;
import studio.model.Customer;
import studio.model.DialogLine;
import studio.model.Employee;
import studio.model.Order;
import studio.model.Revision;
import studio.model.VoiceCharacter;

/** Вся «база данных» студии: по одному репозиторию на каждую сущность логической модели. */
public class Studio {
    public final Repository<Customer> customers = new Repository<>();
    public final Repository<Employee> employees = new Repository<>();
    public final Repository<Order> orders = new Repository<>();
    public final Repository<VoiceCharacter> characters = new Repository<>();
    public final Repository<DialogLine> lines = new Repository<>();
    public final Repository<Actor> actors = new Repository<>();
    public final Repository<Assignment> assignments = new Repository<>();
    public final Repository<AudioFile> audioFiles = new Repository<>();
    public final Repository<Revision> revisions = new Repository<>();
}
