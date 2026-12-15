package class

// Username string `json:"username"  validate:"required,min=3,max=32"`

type ClassRequest struct {
	Name  string `json:"name" validate:"required,min=3,max=32"`
	Grade string `json:"grade" validate:"required,min=3,max=32"`
}
type ClassResponse struct {
	ID         string `json:"id"`
	Name       string `json:"name"`
	Grade      string `json:"grade"`
	Created_at string `json:"created_at"`
	Updated_at string `json:"updated_at"`
}
