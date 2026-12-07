package ma.enset.expedition.aspect;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Objects;

/**
 * Aspect de journalisation implemente par proxy dynamique Java.
 *
 * Chaque appel a une methode de l'interface interceptee produit une ligne
 * contenant le nom de la methode et l'issue : SUCCES ou EXCEPTION.
 */
public final class AspectJournalisation implements InvocationHandler {

    private final Object cible;
    private final Journal journal;

    private AspectJournalisation(Object cible, Journal journal) {
        this.cible = Objects.requireNonNull(cible, "La cible est obligatoire.");
        this.journal = Objects.requireNonNull(journal, "Le journal est obligatoire.");
    }

    public static <T> T creer(T cible, Class<T> interfaceMetier, Journal journal) {
        Objects.requireNonNull(interfaceMetier, "L'interface est obligatoire.");
        Object proxy = Proxy.newProxyInstance(
                interfaceMetier.getClassLoader(),
                new Class<?>[]{interfaceMetier},
                new AspectJournalisation(cible, journal));
        return interfaceMetier.cast(proxy);
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if (method.getDeclaringClass() == Object.class) {
            return method.invoke(cible, args);
        }

        try {
            Object resultat = method.invoke(cible, args);
            journal.enregistrer(method.getName() + " -> SUCCES");
            return resultat;
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            journal.enregistrer(method.getName() + " -> EXCEPTION ("
                    + cause.getClass().getSimpleName() + ": " + messageDe(cause) + ")");
            throw cause;
        } catch (ReflectiveOperationException e) {
            journal.enregistrer(method.getName() + " -> EXCEPTION ("
                    + e.getClass().getSimpleName() + ": " + messageDe(e) + ")");
            throw new IllegalStateException("Impossible d'appeler " + method.getName(), e);
        }
    }

    private static String messageDe(Throwable throwable) {
        return throwable.getMessage() == null ? "sans message" : throwable.getMessage();
    }
}
