package httpx

import (
	"encoding/json"
	"errors"
	"log"
	"net/http"

	"github.com/chornchhayvanichea/attendance-system/internal/platform/apperr"

	"github.com/go-playground/validator/v10"
)

var validate = validator.New()

func WriteJSON(w http.ResponseWriter, status int, v any) {
	w.Header().Set("Content-Type", "application/json")
	w.WriteHeader(status)
	if err := json.NewEncoder(w).Encode(v); err != nil {
		log.Println("Write json:", err)
	}
}

func DecodeJSON(r *http.Request, dst any) error {
	if err := json.NewDecoder(r.Body).Decode(dst); err != nil {
		return apperr.BadRequest("Invalid Json Body")
	}
	return nil
}

func WriteError(w http.ResponseWriter, err error) {
	var appErr *apperr.AppError
	if errors.As(err, &appErr) {
		if appErr.Err != nil {
			log.Println("error: ", appErr.Err)
		}
		WriteJSON(w, appErr.Status, map[string]string{"error": appErr.Message})
		return
	}
	log.Println("unexpected error: ", err)
	WriteJSON(w, http.StatusInternalServerError, map[string]string{"error": "internal server error"})
}

func Validate(dst any) error {
	if err := validate.Struct(dst); err != nil {
		return apperr.BadRequest(err.Error())
	}
	return nil
}
