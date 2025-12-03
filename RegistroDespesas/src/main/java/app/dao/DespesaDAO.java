package app.dao;

import app.model.Despesa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

public class DespesaDAO {

    /**
     * Adiciona uma nova despesa ao banco de dados.
     */
    public void salvarDespesa(Despesa despesa) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction transaction = em.getTransaction();

        try {
            transaction.begin();
            // O JPA atribui o ID automaticamente se o campo estiver anotado com @GeneratedValue
            em.persist(despesa);
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            System.err.println("Erro ao salvar despesa no banco de dados: " + e.getMessage());
            throw new RuntimeException("Falha ao salvar despesa.", e);
        } finally {
            em.close();
        }
    }

    /**
     * Retorna uma lista de todas as despesas usando JPQL (Java Persistence Query Language).
     */
    public List<Despesa> listarDespesas() {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            // JPQL: Seleciona todas as entidades Despesa
            TypedQuery<Despesa> query = em.createQuery("SELECT d FROM Despesa d", Despesa.class);
            return query.getResultList();
        } catch (Exception e) {
            System.err.println("Erro ao listar despesas do banco de dados: " + e.getMessage());
            throw new RuntimeException("Falha ao listar despesas.", e);
        } finally {
            em.close();
        }
    }

    /**
     * Busca uma despesa pelo ID.
     */
    public Optional<Despesa> buscarDespesaPorId(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Despesa despesa = em.find(Despesa.class, id);
            return Optional.ofNullable(despesa);
        } finally {
            em.close();
        }
    }

    /**
     * Atualiza uma despesa existente no banco de dados.
     */
    public void atualizarDespesa(Despesa despesaAtualizada) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction transaction = em.getTransaction();

        try {
            transaction.begin();
            // O método merge é usado para atualizar entidades destacadas
            em.merge(despesaAtualizada);
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            System.err.println("Erro ao atualizar despesa no banco de dados: " + e.getMessage());
            throw new RuntimeException("Falha ao atualizar despesa.", e);
        } finally {
            em.close();
        }
    }

    /**
     * Remove uma despesa do banco de dados com base no ID.
     */
    public void excluirDespesa(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction transaction = em.getTransaction();

        try {
            Despesa despesa = em.find(Despesa.class, id);
            if (despesa != null) {
                transaction.begin();
                // A entidade precisa estar "managed" antes de ser removida.
                em.remove(despesa);
                transaction.commit();
            } else {
                System.err.println("Despesa com ID " + id + " não encontrada para exclusão.");
            }
        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            System.err.println("Erro ao excluir despesa do banco de dados: " + e.getMessage());
            throw new RuntimeException("Falha ao excluir despesa.", e);
        } finally {
            em.close();
        }
    }
}