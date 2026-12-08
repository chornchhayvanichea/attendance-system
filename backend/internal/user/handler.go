package user

import (
	"net/http"

	"github.com/chornchhayvanichea/attendance-system/internal/platform/httpx"
)

type Handler struct {
	svc UserService
}

func NewHandler(svc *UserService) *Handler {
	return &Handler{
		svc: *svc,
	}
}

func (h *Handler) GetAll(w http.ResponseWriter, r *http.Request) {
	users, err := h.svc.GetAll(r.Context())
	if err != nil {
		httpx.WriteError(w, err)
		return
	}
	httpx.WriteJSON(w, http.StatusOK, users)
}
