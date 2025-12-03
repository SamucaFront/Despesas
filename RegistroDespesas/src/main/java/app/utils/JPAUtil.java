package app.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class JPAUtil {

    // O nome da unidade de persistência deve ser o mesmo que está no persistence.xml
    private static final String PERSISTENCE_UNIT_NAME = "universidade";
    private static EntityManagerFactory factory;

    // Bloco estático: Inicializa a fábrica de entidades assim que a classe é carregada.
    static {
        try {
            // Cria a fábrica de entidades lendo o persistence.xml
            factory = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
        } catch (Exception e) {
            System.err.println("Erro ao inicializar EntityManagerFactory: " + e.getMessage());
            // Lança uma exceção fatal se a conexão não puder ser estabelecida
            throw new ExceptionInInitializerError(e);
        }
    }

    /**
     * Retorna um EntityManager pronto para uso.
     * O EntityManager é o objeto principal para interagir com o banco de dados.
     */
    public static EntityManager getEntityManager() {
        // Um novo EntityManager deve ser criado para cada thread/operação (padrão de aplicação desktop)
        return factory.createEntityManager();
    }

    /**
     * Fecha a fábrica de entidades para liberar recursos de conexão com o banco.
     * Deve ser chamado ao final da aplicação (no método stop() da classe App).
     */
    public static void closeEntityManagerFactory() {
        if (factory != null && factory.isOpen()) {
            factory.close();
            System.out.println("EntityManagerFactory fechada com sucesso.");
        }
    }
}