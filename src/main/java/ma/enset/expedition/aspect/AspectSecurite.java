package ma.enset.expedition.aspect;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.Objects;
import ma.enset.expedition.application.AccesRefuseException;
import ma.enset.expedition.application.Utilisateur;

/**
 * Aspect de controle d'acces implemente par proxy dynamique Java.
 *
 * Les methodes sensibles "expedier" et "confirmerLivraison" ne sont executees
 * que si l'appel contient un utilisateur de role AGENT. Le controle a lieu
 * avant l'invocation de la cible : un refus ne peut donc pas changer l'etat.
 */
public final class AspectSecurite implements InvocationHandler {

    private static final String METHODE_EXPEDIER = "expedier";
    private static final String METHODE_CONFIRMER = "confirmerLivraison";

    private final Object cible;

    private AspectSecurite(Object cible) {
        this.cible = Objects.requireNonNull(cible, "La cible est obligatoire.");
    }

    public static <T> T creer(T cible, Class<T> interfaceMetier) {
        Objects.requireNonNull(interfaceMetier, "L'interface est obligatoire.");
        Object proxy = Proxy.newProxyInstance(
                interfaceMetier.getClassLoader(),
                new Class<?>[]{interfaceMetier},
                new AspectSecurite(cible));
        return interfaceMetier.cast(proxy);
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if (method.getDeclaringClass() == Object.class) {
            return method.invoke(cible, args);
        }

        if (estSensible(method.getName())) {
            Utilisateur utilisateur = trouverUtilisateur(args);
            if (utilisateur == null || !utilisateur.estAgent()) {
                throw new AccesRefuseException(
                        "Acces refuse : le role AGENT est requis pour " + method.getName() + ".");
            }
        }

        try {
            return method.invoke(cible, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    private static boolean estSensible(String nomMethode) {
        return METHODE_EXPEDIER.equals(nomMethode) || METHODE_CONFIRMER.equals(nomMethode);
    }

    private static Utilisateur trouverUtilisateur(Object[] args) {
        if (args == null) {
            return null;
        }
        return Arrays.stream(args)
                .filter(Utilisateur.class::isInstance)
                .map(Utilisateur.class::cast)
                .findFirst()
                .orElse(null);
    }
}
