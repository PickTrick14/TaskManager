package com.picktrick.lectureproject.service;

import com.picktrick.lectureproject.configuration.PageConfiguration;
import com.picktrick.lectureproject.db.entity.TaskEntity;
import com.picktrick.lectureproject.db.repository.TaskFilter;
import com.picktrick.lectureproject.db.repository.TaskRepository;
import com.picktrick.lectureproject.meta.Task;
import com.picktrick.lectureproject.meta.TaskMapper;
import com.picktrick.lectureproject.meta.TaskPriority;
import com.picktrick.lectureproject.meta.TaskStatus;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TaskServiceTest {

    private TaskRepository repository;
    private TaskMapper mapper;
    private PageConfiguration pageConf;
    private TaskService service;

    private static final LocalDateTime CREATE_DT = LocalDateTime.of(2026, 1, 1, 10, 0);
    private static final LocalDateTime DEADLINE_DT = LocalDateTime.of(2026, 2, 1, 10, 0);

    @BeforeEach
    void setUp() {
        repository = mock(TaskRepository.class);
        mapper = new TaskMapper();
        pageConf = new PageConfiguration(0, 20);
        service = new TaskService(repository, mapper, pageConf);
    }

    private TaskEntity sampleEntity(Long id, TaskStatus status, Long assignedUserId) {
        return new TaskEntity(
                id,
                1L,
                assignedUserId,
                status,
                CREATE_DT,
                DEADLINE_DT,
                null,
                TaskPriority.Medium
        );
    }

    // ---------- getTaskById ----------

    @Test
    void getTaskById_returnsMappedTask_whenFound() {
        TaskEntity entity = sampleEntity(5L, TaskStatus.CREATED, 2L);
        when(repository.findById(5L)).thenReturn(Optional.of(entity));

        Task result = service.getTaskById(5L);

        assertThat(result.id()).isEqualTo(5L);
        assertThat(result.status()).isEqualTo(TaskStatus.CREATED);
        assertThat(result.assignedUserId()).isEqualTo(2L);
    }

    @Test
    void getTaskById_throwsEntityNotFound_whenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getTaskById(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ---------- getTasksByFilter ----------

    @Test
    void getTasksByFilter_usesProvidedPageSizeAndPageNum() {
        TaskFilter filter = new TaskFilter(
                1L, 2L, TaskStatus.CREATED,
                CREATE_DT, DEADLINE_DT, null,
                TaskPriority.Low, 5, 3
        );

        when(repository.findAllByFilter(any(), any(), any(), any(), any()))
                .thenReturn(List.of());

        service.getTasksByFilter(filter);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository).findAllByFilter(
                org.mockito.ArgumentMatchers.eq(1L),
                org.mockito.ArgumentMatchers.eq(2L),
                org.mockito.ArgumentMatchers.eq(TaskStatus.CREATED),
                org.mockito.ArgumentMatchers.eq(TaskPriority.Low),
                pageableCaptor.capture()
        );

        Pageable page = pageableCaptor.getValue();
        assertThat(page.getPageSize()).isEqualTo(5);
        assertThat(page.getPageNumber()).isEqualTo(3);
    }

    @Test
    void getTasksByFilter_fallsBackToPageConfigurationDefaults_whenNullPaging() {
        TaskFilter filter = new TaskFilter(
                1L, null, null, null, null, null, null, null, null
        );
        when(repository.findAllByFilter(any(), any(), any(), any(), any()))
                .thenReturn(List.of());

        service.getTasksByFilter(filter);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository).findAllByFilter(any(), any(), any(), any(), pageableCaptor.capture());
        assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(pageConf.defaultSize());
        assertThat(pageableCaptor.getValue().getPageNumber()).isEqualTo(pageConf.defaultNum());
    }

    @Test
    void getTasksByFilter_mapsAllReturnedEntities() {
        TaskFilter filter = new TaskFilter(
                1L, null, null, null, null, null, null, 10, 0
        );
        List<TaskEntity> entities = List.of(
                sampleEntity(1L, TaskStatus.CREATED, null),
                sampleEntity(2L, TaskStatus.IN_PROGRESS, 9L)
        );
        when(repository.findAllByFilter(any(), any(), any(), any(), any()))
                .thenReturn(entities);

        List<Task> result = service.getTasksByFilter(filter);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(1).id()).isEqualTo(2L);
        assertThat(result.get(1).assignedUserId()).isEqualTo(9L);
    }

    // ---------- createTask ----------

    @Test
    void createTask_persists_whenValid() {
        Task input = new Task(null, 1L, 2L, null, CREATE_DT, DEADLINE_DT, null, TaskPriority.Medium);

        when(repository.save(any(TaskEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        Task result = service.createTask(input);

        ArgumentCaptor<TaskEntity> captor = ArgumentCaptor.forClass(TaskEntity.class);
        verify(repository).save(captor.capture());
        TaskEntity saved = captor.getValue();
        assertThat(saved.getCreatorId()).isEqualTo(1L);
        assertThat(saved.getAssignedUserId()).isEqualTo(2L);
        assertThat(saved.getPriority()).isEqualTo(TaskPriority.Medium);
        assertThat(saved.getCreateDateTime()).isEqualTo(CREATE_DT);
        assertThat(saved.getDeadlineDate()).isEqualTo(DEADLINE_DT);

        assertThat(result.creatorId()).isEqualTo(1L);
    }

    @Test
    void createTask_rejects_whenStatusNotNull() {
        Task input = new Task(null, 1L, 2L, TaskStatus.CREATED, CREATE_DT, DEADLINE_DT, null, TaskPriority.Medium);

        assertThatThrownBy(() -> service.createTask(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Status");

        verify(repository, never()).save(any());
    }

    @Test
    void createTask_rejects_whenCreateDateAfterDeadline() {
        LocalDateTime lateCreate = DEADLINE_DT.plusDays(1);
        Task input = new Task(null, 1L, 2L, null, lateCreate, DEADLINE_DT, null, TaskPriority.Medium);

        assertThatThrownBy(() -> service.createTask(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Deadline");

        verify(repository, never()).save(any());
    }

    // ---------- updateTask ----------

    @Test
    void updateTask_savesMappedEntityWithOriginalId() {
        TaskEntity existing = sampleEntity(10L, TaskStatus.IN_PROGRESS, 2L);
        when(repository.findById(10L)).thenReturn(Optional.of(existing));
        when(repository.save(any(TaskEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        Task update = new Task(
                null, 1L, 3L, TaskStatus.IN_PROGRESS,
                CREATE_DT, DEADLINE_DT, null, TaskPriority.High
        );

        Task result = service.updateTask(10L, update);

        ArgumentCaptor<TaskEntity> captor = ArgumentCaptor.forClass(TaskEntity.class);
        verify(repository).save(captor.capture());
        TaskEntity saved = captor.getValue();
        assertThat(saved.getId()).isEqualTo(10L);
        assertThat(saved.getAssignedUserId()).isEqualTo(3L);
        assertThat(saved.getPriority()).isEqualTo(TaskPriority.High);

        assertThat(result.id()).isEqualTo(10L);
        assertThat(result.assignedUserId()).isEqualTo(3L);
    }

    @Test
    void updateTask_throwsEntityNotFound_whenMissing() {
        when(repository.findById(55L)).thenReturn(Optional.empty());

        Task update = new Task(null, 1L, null, null, CREATE_DT, DEADLINE_DT, null, TaskPriority.Low);

        assertThatThrownBy(() -> service.updateTask(55L, update))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("55");

        verify(repository, never()).save(any());
    }

    @Test
    void updateTask_rejects_whenMovingFromDoneToCreated() {
        TaskEntity existing = sampleEntity(7L, TaskStatus.DONE, 2L);
        when(repository.findById(7L)).thenReturn(Optional.of(existing));

        Task update = new Task(
                null, 1L, 2L, TaskStatus.CREATED,
                CREATE_DT, DEADLINE_DT, null, TaskPriority.Low
        );

        assertThatThrownBy(() -> service.updateTask(7L, update))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("DONE")
                .hasMessageContaining("CREATED");

        verify(repository, never()).save(any());
    }

    // ---------- deleteTask ----------

    @Test
    void deleteTask_deletes_whenFound() {
        TaskEntity existing = sampleEntity(3L, TaskStatus.CREATED, null);
        when(repository.findById(3L)).thenReturn(Optional.of(existing));

        service.deleteTask(3L);

        verify(repository).delete(existing);
    }

    @Test
    void deleteTask_throwsEntityNotFound_whenMissing() {
        when(repository.findById(33L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteTask(33L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("33");

        verify(repository, never()).delete(any(TaskEntity.class));
    }

    // ---------- startTask ----------

    @Test
    void startTask_setsStatusInProgress_andPersists() {
        TaskEntity existing = sampleEntity(4L, TaskStatus.CREATED, 2L);
        when(repository.findById(4L)).thenReturn(Optional.of(existing));
        when(repository.findAllByAssignedUserId(2L)).thenReturn(List.of(existing));
        when(repository.save(any(TaskEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        Task result = service.startTask(4L);

        assertThat(existing.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
        assertThat(result.status()).isEqualTo(TaskStatus.IN_PROGRESS);
        verify(repository).save(existing);
    }

    @Test
    void startTask_throwsEntityNotFound_whenMissing() {
        when(repository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.startTask(404L))
                .isInstanceOf(EntityNotFoundException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void startTask_rejects_whenAssignedUserIdMissing() {
        TaskEntity existing = sampleEntity(4L, TaskStatus.CREATED, null);
        when(repository.findById(4L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.startTask(4L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("user is not assigned");

        verify(repository, never()).save(any());
    }

    @Test
    void startTask_rejects_whenAssigneeHasMoreThanFiveTasks() {
        TaskEntity existing = sampleEntity(4L, TaskStatus.CREATED, 2L);
        when(repository.findById(4L)).thenReturn(Optional.of(existing));

        // Current rule: `size > 4` triggers the error (i.e. 5+ tasks rejects).
        List<TaskEntity> busy = List.of(
                sampleEntity(1L, TaskStatus.IN_PROGRESS, 2L),
                sampleEntity(2L, TaskStatus.IN_PROGRESS, 2L),
                sampleEntity(3L, TaskStatus.IN_PROGRESS, 2L),
                sampleEntity(4L, TaskStatus.IN_PROGRESS, 2L),
                sampleEntity(5L, TaskStatus.IN_PROGRESS, 2L)
        );
        when(repository.findAllByAssignedUserId(2L)).thenReturn(busy);

        assertThatThrownBy(() -> service.startTask(4L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("too busy");

        verify(repository, never()).save(any());
    }

    @Test
    void startTask_allows_whenAssigneeHasExactlyFourTasks() {
        TaskEntity existing = sampleEntity(4L, TaskStatus.CREATED, 2L);
        when(repository.findById(4L)).thenReturn(Optional.of(existing));
        List<TaskEntity> four = List.of(
                sampleEntity(1L, TaskStatus.IN_PROGRESS, 2L),
                sampleEntity(2L, TaskStatus.IN_PROGRESS, 2L),
                sampleEntity(3L, TaskStatus.IN_PROGRESS, 2L),
                sampleEntity(4L, TaskStatus.IN_PROGRESS, 2L)
        );
        when(repository.findAllByAssignedUserId(2L)).thenReturn(four);
        when(repository.save(any(TaskEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        Task result = service.startTask(4L);

        assertThat(result.status()).isEqualTo(TaskStatus.IN_PROGRESS);
        verify(repository, times(1)).save(existing);
    }

    // ---------- completeTask ----------

    @Test
    void completeTask_setsStatusDoneAndDoneDateTime() {
        TaskEntity existing = sampleEntity(8L, TaskStatus.IN_PROGRESS, 2L);
        when(repository.findById(8L)).thenReturn(Optional.of(existing));
        when(repository.save(any(TaskEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        LocalDateTime before = LocalDateTime.now();
        Task result = service.completeTask(8L);
        LocalDateTime after = LocalDateTime.now();

        assertThat(result.status()).isEqualTo(TaskStatus.DONE);
        assertThat(result.doneDateTime()).isNotNull();
        assertThat(result.doneDateTime()).isBetween(before, after);
        assertThat(existing.getStatus()).isEqualTo(TaskStatus.DONE);
        verify(repository).save(existing);
    }

    @Test
    void completeTask_throwsEntityNotFound_whenMissing() {
        when(repository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.completeTask(404L))
                .isInstanceOf(EntityNotFoundException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void completeTask_rejects_whenAssignedUserIdMissing() {
        TaskEntity existing = sampleEntity(8L, TaskStatus.IN_PROGRESS, null);
        when(repository.findById(8L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.completeTask(8L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("user is not assigned");

        verify(repository, never()).save(any());
    }

    @Test
    void completeTask_rejects_whenDeadlineMissing() {
        TaskEntity existing = sampleEntity(8L, TaskStatus.IN_PROGRESS, 2L);
        existing.setDeadlineDate(null);
        when(repository.findById(8L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.completeTask(8L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("no deadline date");

        verify(repository, never()).save(any());
    }
}
