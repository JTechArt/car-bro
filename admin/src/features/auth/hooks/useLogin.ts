import { useMutation } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import { loginAdmin } from '../api/authApi';
import { useAuthStore } from '@/store/authStore';
export function useLogin() {
  const navigate = useNavigate();
  const login = useAuthStore((s) => s.login);
  return useMutation({
    mutationFn: loginAdmin,
    onSuccess: ({ token, admin }) => { login(token, admin); navigate('/dashboard'); },
  });
}
