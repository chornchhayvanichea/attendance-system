package auth

import (
	"encoding/json"
	"net/http"

	"github.com/chornchhayvanichea/attendance-system/internal/platform/httpx"
)

// DI from service
type Handler struct {
	svc AuthService
}

func NewHandler(svc *AuthService) *Handler {
	return &Handler{svc: *svc}
}

func (h *Handler) Register(w http.ResponseWriter, r *http.Request) {
	// define req body
	var req RegisterRequest
	// decode the body
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		httpx.WriteError(w, err)
		return
	}
	// validate
	if err := httpx.Validate(req); err != nil {
		httpx.WriteError(w, err)
		return
	}
	// apply service
	res, err := h.svc.Register(r.Context(), req)
	if err != nil {
		httpx.WriteError(w, err)
		return
	}
	// response
	httpx.WriteJSON(w, http.StatusCreated, res)
}

func (h *Handler) Login(w http.ResponseWriter, r *http.Request) {
	var req LoginRequest
	if err := httpx.DecodeJSON(r, &req); err != nil {
		httpx.WriteError(w, err)
		return
	}
	if err := httpx.Validate(req); err != nil {
		httpx.WriteError(w, err)
		return
	}
	res, err := h.svc.Login(r.Context(), req)
	if err != nil {
		httpx.WriteError(w, err)
		return
	}
	httpx.WriteJSON(w, http.StatusOK, res)
}
