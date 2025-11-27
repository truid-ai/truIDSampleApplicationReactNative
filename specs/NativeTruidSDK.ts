import type { TurboModule } from 'react-native';
import { TurboModuleRegistry } from 'react-native';

export interface Spec extends TurboModule {
  launchTruID(): Promise<{
    sessionID: string;
    status: boolean;
    error: string | null;
  }>;
}

export default TurboModuleRegistry.getEnforcing<Spec>('NativeTruidSDK');
