import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useLogin } from '../hooks/useLogin';
import { Button } from '@/components/ui/Button';

const schema = z.object({
  email: z.string().min(1, 'Email is required').email('Invalid email'),
  password: z.string().min(6, 'Password must be at least 6 characters'),
});
type FormValues = z.infer<typeof schema>;

export function LoginPage() {
  const { mutate: login, isPending, error } = useLogin();
  const { register, handleSubmit, formState: { errors } } = useForm<FormValues>({ resolver: zodResolver(schema) });
  const onSubmit = (values: FormValues) => login(values);
  const errorMessage = error
    ? ((error as { response?: { data?: { message?: string } } }).response?.data?.message ?? (error instanceof Error ? error.message : 'Invalid credentials'))
    : null;
  return (
    <div className="min-h-screen bg-gray-50 flex items-center justify-center">
      <div className="bg-white rounded-2xl shadow-lg w-full max-w-md p-8">
        <div className="text-center mb-8"><div className="inline-flex items-center justify-center w-14 h-14 bg-blue-600 rounded-2xl mb-4"><span className="text-2xl text-white font-bold">C</span></div><h1 className="text-2xl font-bold text-gray-900">Car-bro Admin</h1><p className="text-gray-500 mt-1 text-sm">Sign in to the operations panel</p></div>
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-5">
          <div><label htmlFor="email" className="block text-sm font-medium text-gray-700 mb-1">Email</label><input id="email" type="email" autoComplete="email" {...register('email')} className="w-full border border-gray-300 rounded-lg px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500" placeholder="admin@carbro.am" />{errors.email && <p className="mt-1 text-xs text-red-600">{errors.email.message}</p>}</div>
          <div><label htmlFor="password" className="block text-sm font-medium text-gray-700 mb-1">Password</label><input id="password" type="password" autoComplete="current-password" {...register('password')} className="w-full border border-gray-300 rounded-lg px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500" placeholder="••••••••" />{errors.password && <p className="mt-1 text-xs text-red-600">{errors.password.message}</p>}</div>
          {errorMessage && <div className="bg-red-50 border border-red-200 rounded-lg px-4 py-3"><p className="text-sm text-red-700">{errorMessage}</p></div>}
          <Button type="submit" loading={isPending} className="w-full" size="lg">Sign In</Button>
        </form>
      </div>
    </div>
  );
}
