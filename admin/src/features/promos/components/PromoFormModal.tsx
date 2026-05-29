import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { createPromo } from '../api/promoApi';
import { useToast } from '@/hooks/useToast';
import { Modal } from '@/components/ui/Modal';
import { Button } from '@/components/ui/Button';

const schema = z.object({
  code: z.string().min(1, 'Code is required').toUpperCase(),
  discountType: z.enum(['PERCENT', 'FIXED'] as const),
  value: z.number({ invalid_type_error: 'Value must be a number' }).positive('Value must be positive'),
  maxUses: z.number({ invalid_type_error: 'Max uses must be a number' }).int().positive('Max uses must be positive'),
  expiresAt: z.string().min(1, 'Expiry date is required'),
  active: z.boolean().default(true),
});

type FormValues = z.infer<typeof schema>;

interface PromoFormModalProps {
  open: boolean;
  onClose: () => void;
}

export function PromoFormModal({ open, onClose }: PromoFormModalProps) {
  const qc = useQueryClient();
  const toast = useToast();
  const { register, handleSubmit, formState: { errors }, reset } = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { discountType: 'PERCENT', active: true },
  });

  const { mutate, isPending } = useMutation({
    mutationFn: (values: FormValues) => createPromo({
      code: values.code,
      discountType: values.discountType,
      value: values.value,
      maxUses: values.maxUses,
      expiresAt: new Date(values.expiresAt).toISOString(),
      active: values.active,
    }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['promos'] });
      toast.success('Promo created');
      reset();
      onClose();
    },
    onError: () => toast.error('Failed to create promo'),
  });

  return (
    <Modal open={open} onClose={onClose} title="Create Promo Code">
      <form onSubmit={handleSubmit(v => mutate(v))} className="space-y-4">
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">Code *</label>
          <input {...register('code')} className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm uppercase" placeholder="e.g. SUMMER20" />
          {errors.code && <p className="text-xs text-red-600 mt-1">{errors.code.message}</p>}
        </div>
        <div className="grid grid-cols-2 gap-3">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Discount Type</label>
            <select {...register('discountType')} className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm">
              <option value="PERCENT">Percent (%)</option>
              <option value="FIXED">Fixed (AMD)</option>
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Value *</label>
            <input type="number" {...register('value', { valueAsNumber: true })} className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm" />
            {errors.value && <p className="text-xs text-red-600 mt-1">{errors.value.message}</p>}
          </div>
        </div>
        <div className="grid grid-cols-2 gap-3">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Max Uses *</label>
            <input type="number" {...register('maxUses', { valueAsNumber: true })} className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm" />
            {errors.maxUses && <p className="text-xs text-red-600 mt-1">{errors.maxUses.message}</p>}
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Expires At *</label>
            <input type="date" {...register('expiresAt')} className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm" />
            {errors.expiresAt && <p className="text-xs text-red-600 mt-1">{errors.expiresAt.message}</p>}
          </div>
        </div>
        <div className="flex justify-end gap-3 pt-2">
          <Button variant="secondary" type="button" onClick={onClose}>Cancel</Button>
          <Button type="submit" loading={isPending}>Create Promo</Button>
        </div>
      </form>
    </Modal>
  );
}
