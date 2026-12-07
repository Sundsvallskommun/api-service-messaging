package se.sundsvall.messaging.api.validation.impl;

import jakarta.validation.ConstraintValidatorContext;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.sundsvall.messaging.model.InvoiceType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static se.sundsvall.messaging.TestDataFactory.createValidDigitalInvoiceRequest;
import static se.sundsvall.messaging.model.InvoiceType.INVOICE;
import static se.sundsvall.messaging.model.InvoiceType.REMINDER;

@ExtendWith(MockitoExtension.class)
class ValidDigitalInvoiceDueDateConstraintValidatorTest {

	private static final LocalDate TODAY = LocalDate.now(ZoneId.of("Europe/Stockholm"));

	@InjectMocks
	private ValidDigitalInvoiceDueDateConstraintValidator validator;

	@Mock(answer = Answers.CALLS_REAL_METHODS)
	private ConstraintValidatorContext mockContext;

	@Mock(answer = Answers.CALLS_REAL_METHODS)
	private ConstraintValidatorContext.ConstraintViolationBuilder mockViolationBuilder;

	@Mock(answer = Answers.CALLS_REAL_METHODS)
	private ConstraintValidatorContext.ConstraintViolationBuilder.NodeBuilderCustomizableContext mockNodeBuilder;

	@ParameterizedTest
	@EnumSource(InvoiceType.class)
	void testValidRequest_WithFutureDueDate(final InvoiceType type) {
		// Arrange
		final var validRequest = createValidDigitalInvoiceRequest();
		final var request = validRequest
			.withType(type)
			.withDetails(validRequest.details().withDueDate(TODAY.plusDays(1)));

		// Act
		final var result = validator.isValid(request, mockContext);

		// Assert
		assertThat(result).isTrue();
		verifyNoInteractions(mockContext);
	}

	@ParameterizedTest
	@ValueSource(longs = {
		0, -1
	})
	void testValidRequest_ReminderWithDueDateNotInFuture(final long daysFromToday) {
		// Arrange
		final var validRequest = createValidDigitalInvoiceRequest();
		final var request = validRequest
			.withType(REMINDER)
			.withDetails(validRequest.details().withDueDate(TODAY.plusDays(daysFromToday)));

		// Act
		final var result = validator.isValid(request, mockContext);

		// Assert
		assertThat(result).isTrue();
		verifyNoInteractions(mockContext);
	}

	@ParameterizedTest
	@ValueSource(longs = {
		0, -1
	})
	void testInvalidRequest_InvoiceWithDueDateNotInFuture(final long daysFromToday) {
		// Arrange
		final var validRequest = createValidDigitalInvoiceRequest();
		final var request = validRequest
			.withType(INVOICE)
			.withDetails(validRequest.details().withDueDate(TODAY.plusDays(daysFromToday)));
		when(mockContext.getDefaultConstraintMessageTemplate()).thenReturn("Due date must be a future date for an invoice");
		when(mockContext.buildConstraintViolationWithTemplate(anyString())).thenReturn(mockViolationBuilder);
		when(mockViolationBuilder.addPropertyNode(anyString())).thenReturn(mockNodeBuilder);
		when(mockNodeBuilder.addPropertyNode(anyString())).thenReturn(mockNodeBuilder);
		when(mockNodeBuilder.addConstraintViolation()).thenReturn(mockContext);

		// Act
		final var result = validator.isValid(request, mockContext);

		// Assert
		assertThat(result).isFalse();
		verify(mockContext).disableDefaultConstraintViolation();
		verify(mockContext).buildConstraintViolationWithTemplate("Due date must be a future date for an invoice");
		verify(mockViolationBuilder).addPropertyNode("details");
		verify(mockNodeBuilder).addPropertyNode("dueDate");
		verify(mockNodeBuilder).addConstraintViolation();
	}

	@Test
	void testValidRequest_NullDetails() {
		// Arrange
		final var request = createValidDigitalInvoiceRequest().withDetails(null);

		// Act
		final var result = validator.isValid(request, mockContext);

		// Assert
		assertThat(result).isTrue();
		verifyNoInteractions(mockContext);
	}

	@Test
	void testValidRequest_NullDueDate() {
		// Arrange
		final var validRequest = createValidDigitalInvoiceRequest();
		final var request = validRequest.withDetails(validRequest.details().withDueDate(null));

		// Act
		final var result = validator.isValid(request, mockContext);

		// Assert
		assertThat(result).isTrue();
		verifyNoInteractions(mockContext);
	}

	@Test
	void testValidRequest_NullRequest() {
		// Act
		final var result = validator.isValid(null, mockContext);

		// Assert
		assertThat(result).isTrue();
		verifyNoInteractions(mockContext);
	}
}
