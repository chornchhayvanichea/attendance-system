package apperr

import (
	"net/http"
)

type AppError struct {
	Status  int
	Message string
	Err     error
}

func (e *AppError) Error() string { return e.Message }
func (e *AppError) Unwrap() error { return e.Err }

func NotFound(msg string) *AppError {
	return &AppError{
		Status:  http.StatusNotFound,
		Message: msg,
	}
}

func BadRequest(msg string) *AppError {
	return &AppError{
		Status:  http.StatusBadRequest,
		Message: msg,
	}
}

func Unauthorized(msg string) *AppError {
	return &AppError{
		Status:  http.StatusUnauthorized,
		Message: msg,
	}
}

func Forbidden(msg string) *AppError {
	return &AppError{
		Status:  http.StatusForbidden,
		Message: msg,
	}
}

func Conflict(msg string) *AppError {
	return &AppError{
		Status:  http.StatusConflict,
		Message: msg,
	}
}

func Internal(msg string) *AppError {
	return &AppError{
		Status:  http.StatusInternalServerError,
		Message: msg,
	}
}
