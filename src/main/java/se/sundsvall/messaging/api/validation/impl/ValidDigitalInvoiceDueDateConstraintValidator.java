package se.sundsvall.messaging.api.validation.impl;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.LocalDate;
import java.time.ZoneId;
import se.sundsvall.messaging.api.model.request.DigitalInvoiceRequest;
import se.sundsvall.messaging.api.validation.ValidDigitalInvoiceDueDate;

import static java.util.Objects.isNull;
import static se.sundsvall.messaging.model.InvoiceType.INVOICE;

public class ValidDigitalInvoiceDueDateConstraintValidator implements ConstraintValidator<ValidDigitalInvoiceDueDate, DigitalInvoiceRequest> {

	private static final ZoneId ZONE = ZoneId.of("Europe/Stockholm");

	@Override
	public boolean isValid(final DigitalInvoiceRequest request, final ConstraintValidatorContext context) {
		if (isNull(request) || request.type() != INVOICE || isNull(request.details()) || isNull(request.details().dueDate())) {
			return true;
		}

		if (request.details().dueDate().isAfter(LocalDate.now(ZONE))) {
			return true;
		}

		context.disableDefaultConstraintViolation();
		context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
			.addPropertyNode("details")
			.addPropertyNode("dueDate")
			.addConstraintViolation();
		return false;
	}
}
